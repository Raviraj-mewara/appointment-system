package com.appointment.appointment_system.service;

import com.appointment.appointment_system.dto.request.CreateCustomerRequest;
import com.appointment.appointment_system.dto.response.CustomerResponse;
import com.appointment.appointment_system.entity.Customer;
import com.appointment.appointment_system.exception.DuplicateResourceException;
import com.appointment.appointment_system.exception.ResourceNotFoundException;
import com.appointment.appointment_system.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Customer with email " + request.getEmail() + " already exists"
            );
        }
        Customer customer = Customer.builder()
                .name(request.getName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .build();
        return mapToResponse(customerRepository.save(customer));
    }

    public CustomerResponse getCustomerById(Long id) {
        return mapToResponse(customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer", id)));
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private CustomerResponse mapToResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .name(customer.getName())
                .phone(customer.getPhone())
                .email(customer.getEmail())
                .createdAt(customer.getCreatedAt())
                .build();
    }
}