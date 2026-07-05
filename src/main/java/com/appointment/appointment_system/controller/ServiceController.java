package com.appointment.appointment_system.controller;

import com.appointment.appointment_system.dto.request.CreateServiceRequest;
import com.appointment.appointment_system.dto.response.ApiResponse;
import com.appointment.appointment_system.dto.response.ServiceResponse;
import com.appointment.appointment_system.service.SalonServiceCatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/services")
@RequiredArgsConstructor
public class ServiceController {

    private final SalonServiceCatalogService salonServiceCatalogService;

    @PostMapping
    public ResponseEntity<ApiResponse<ServiceResponse>> createService(
            @Valid @RequestBody CreateServiceRequest request) {
        ServiceResponse response =
                salonServiceCatalogService.createService(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Service created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceResponse>> getServiceById(
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Service fetched successfully",
                salonServiceCatalogService.getServiceById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ServiceResponse>>> getAllServices() {
        return ResponseEntity.ok(ApiResponse.success(
                "Services fetched successfully",
                salonServiceCatalogService.getAllServices()));
    }
}