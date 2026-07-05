package com.appointment.appointment_system.service;

import com.appointment.appointment_system.dto.request.CreateServiceRequest;
import com.appointment.appointment_system.dto.response.ServiceResponse;
import com.appointment.appointment_system.entity.SalonService;
import com.appointment.appointment_system.exception.DuplicateResourceException;
import com.appointment.appointment_system.exception.ResourceNotFoundException;
import com.appointment.appointment_system.repository.SalonServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SalonServiceCatalogService {

    private final SalonServiceRepository salonServiceRepository;

    @Transactional
    public ServiceResponse createService(CreateServiceRequest request) {
        if (salonServiceRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException(
                    "Service with name " + request.getName() + " already exists"
            );
        }
        SalonService service = SalonService.builder()
                .name(request.getName())
                .durationMinutes(request.getDurationMinutes())
                .price(request.getPrice())
                .build();
        return mapToResponse(salonServiceRepository.save(service));
    }

    public ServiceResponse getServiceById(Long id) {
        return mapToResponse(salonServiceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Service", id)));
    }

    public List<ServiceResponse> getAllServices() {
        return salonServiceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ServiceResponse mapToResponse(SalonService service) {
        return ServiceResponse.builder()
                .id(service.getId())
                .name(service.getName())
                .durationMinutes(service.getDurationMinutes())
                .price(service.getPrice())
                .build();
    }
}