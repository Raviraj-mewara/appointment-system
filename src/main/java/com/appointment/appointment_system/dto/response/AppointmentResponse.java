package com.appointment.appointment_system.dto.response;

import com.appointment.appointment_system.entity.AppointmentStatus;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentResponse {
    private Long appointmentId;
    private Long customerId;
    private String customerName;
    private Long serviceId;
    private String serviceName;
    private Long staffId;
    private String staffName;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private AppointmentStatus status;
}