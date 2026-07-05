package com.appointment.appointment_system.service;

import com.appointment.appointment_system.dto.request.CreateStaffRequest;
import com.appointment.appointment_system.dto.response.StaffResponse;
import com.appointment.appointment_system.entity.Staff;
import com.appointment.appointment_system.exception.DuplicateResourceException;
import com.appointment.appointment_system.exception.ResourceNotFoundException;
import com.appointment.appointment_system.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final StaffRepository staffRepository;

    @Transactional
    public StaffResponse createStaff(CreateStaffRequest request) {
        if (staffRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException(
                    "Staff with name " + request.getName() + " already exists"
            );
        }
        Staff staff = Staff.builder()
                .name(request.getName())
                .role(request.getRole())
                .build();
        return mapToResponse(staffRepository.save(staff));
    }

    public StaffResponse getStaffById(Long id) {
        return mapToResponse(staffRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Staff", id)));
    }

    public List<StaffResponse> getAllStaff() {
        return staffRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private StaffResponse mapToResponse(Staff staff) {
        return StaffResponse.builder()
                .id(staff.getId())
                .name(staff.getName())
                .role(staff.getRole())
                .build();
    }
}