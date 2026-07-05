package com.appointment.appointment_system.notification;

import com.appointment.appointment_system.entity.Appointment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    public void sendBookingConfirmation(Appointment appointment) {
        // In production this would call an SMS provider API
        // like Twilio, MSG91 etc.
        // For now we simulate with a log message
        log.info("SMS SENT → Customer: {} | Appointment: {} | Date: {} | Time: {} | Staff: {}",
                appointment.getCustomer().getName(),
                appointment.getId(),
                appointment.getAppointmentDate(),
                appointment.getStartTime(),
                appointment.getStaff().getName()
        );
    }

    public void sendCancellationNotification(Appointment appointment) {
        log.info("SMS SENT → Cancellation | Customer: {} | Appointment: {} | Date: {} | Time: {}",
                appointment.getCustomer().getName(),
                appointment.getId(),
                appointment.getAppointmentDate(),
                appointment.getStartTime()
        );
    }
}