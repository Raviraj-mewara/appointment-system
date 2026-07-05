package com.appointment.appointment_system.controller;

import com.appointment.appointment_system.dto.request.CreateStaffRequest;
import com.appointment.appointment_system.dto.response.ApiResponse;
import com.appointment.appointment_system.dto.response.StaffResponse;
import com.appointment.appointment_system.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @PostMapping
    public ResponseEntity<ApiResponse<StaffResponse>> createStaff(
            @Valid @RequestBody CreateStaffRequest request) {
        StaffResponse response = staffService.createStaff(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Staff created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StaffResponse>> getStaffById(
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Staff fetched successfully",
                staffService.getStaffById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<StaffResponse>>> getAllStaff() {
        return ResponseEntity.ok(ApiResponse.success(
                "Staff fetched successfully",
                staffService.getAllStaff()));
    }
}