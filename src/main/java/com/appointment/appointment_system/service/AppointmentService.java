package com.appointment.appointment_system.service;

import com.appointment.appointment_system.dto.request.CreateAppointmentRequest;
import com.appointment.appointment_system.dto.response.AppointmentResponse;
import com.appointment.appointment_system.entity.*;
import com.appointment.appointment_system.exception.*;
import com.appointment.appointment_system.notification.NotificationService;
import com.appointment.appointment_system.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final CustomerRepository customerRepository;
    private final SalonServiceRepository salonServiceRepository;
    private final StaffRepository staffRepository;
    private final NotificationService notificationService;

    // working hours
    private static final LocalTime OPENING_TIME = LocalTime.of(9, 0);
    private static final LocalTime CLOSING_TIME = LocalTime.of(20, 0);

    @Transactional
    public AppointmentResponse createAppointment(
            CreateAppointmentRequest request) {

        // step 1 — validate customer
        Customer customer = customerRepository
                .findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer", request.getCustomerId()));

        // step 2 — validate service
        SalonService service = salonServiceRepository
                .findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Service", request.getServiceId()));

        // step 3 — validate staff
        Staff staff = staffRepository
                .findById(request.getStaffId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Staff", request.getStaffId()));

        // step 4 — calculate end time
        LocalTime endTime = request.getStartTime()
                .plusMinutes(service.getDurationMinutes());

        // step 5 — validate working hours
        if (request.getStartTime().isBefore(OPENING_TIME) ||
                endTime.isAfter(CLOSING_TIME)) {
            throw new InvalidOperationException(
                    "Appointment must be within working hours 09:00 - 20:00"
            );
        }

        // step 6 — check slot conflict
        boolean isOverlapping = appointmentRepository
                .existsOverlappingAppointment(
                        request.getStaffId(),
                        request.getDate(),
                        request.getStartTime(),
                        endTime
                );

        if (isOverlapping) {
            throw new SlotNotAvailableException(
                    "Staff is not available at the requested time slot"
            );
        }

        // step 7 — create and save appointment
        Appointment appointment = Appointment.builder()
                .customer(customer)
                .service(service)
                .staff(staff)
                .appointmentDate(request.getDate())
                .startTime(request.getStartTime())
                .endTime(endTime)
                .build();

        Appointment saved = appointmentRepository.save(appointment);

        // step 8 — send notification
        notificationService.sendBookingConfirmation(saved);

        return mapToResponse(saved);
    }

    public AppointmentResponse getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Appointment", id));
        return mapToResponse(appointment);
    }

    public List<AppointmentResponse> getAppointmentsByDate(
            LocalDate date) {
        return appointmentRepository.findByAppointmentDate(date)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<LocalTime> getAvailableSlots(
            Long staffId, LocalDate date) {

        // validate staff exists
        staffRepository.findById(staffId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Staff", staffId));

        // get all booked appointments for staff on date
        List<Appointment> booked = appointmentRepository
                .findByStaffIdAndAppointmentDateAndStatusNot(
                        staffId, date, AppointmentStatus.CANCELLED);

        // generate all possible slots in 30 min intervals
        List<LocalTime> availableSlots = new ArrayList<>();
        LocalTime slot = OPENING_TIME;

        while (slot.isBefore(CLOSING_TIME)) {
            final LocalTime slotStart = slot;
            final LocalTime slotEnd = slot.plusMinutes(30);

            // check if this slot overlaps with any booked appointment
            boolean isBooked = booked.stream().anyMatch(a ->
                    a.getStartTime().isBefore(slotEnd) &&
                            a.getEndTime().isAfter(slotStart)
            );

            if (!isBooked) {
                availableSlots.add(slotStart);
            }

            slot = slot.plusMinutes(30);
        }

        return availableSlots;
    }

    @Transactional
    public void cancelAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Appointment", id));

        // business rule — already cancelled
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidOperationException(
                    "Appointment is already cancelled"
            );
        }

        // business rule — cannot cancel completed appointment
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new InvalidOperationException(
                    "Cannot cancel a completed appointment"
            );
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        // send cancellation notification
        notificationService.sendCancellationNotification(appointment);
    }

    private AppointmentResponse mapToResponse(Appointment a) {
        return AppointmentResponse.builder()
                .appointmentId(a.getId())
                .customerId(a.getCustomer().getId())
                .customerName(a.getCustomer().getName())
                .serviceId(a.getService().getId())
                .serviceName(a.getService().getName())
                .staffId(a.getStaff().getId())
                .staffName(a.getStaff().getName())
                .date(a.getAppointmentDate())
                .startTime(a.getStartTime())
                .endTime(a.getEndTime())
                .status(a.getStatus())
                .build();
    }
}