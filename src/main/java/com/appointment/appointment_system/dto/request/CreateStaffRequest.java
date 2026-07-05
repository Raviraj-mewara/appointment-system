package com.appointment.appointment_system.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateStaffRequest {

    @NotBlank(message = "Staff name is required")
    private String name;

    @NotBlank(message = "Role is required")
    private String role;
}