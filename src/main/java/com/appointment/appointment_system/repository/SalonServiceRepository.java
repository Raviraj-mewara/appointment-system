package com.appointment.appointment_system.repository;

import com.appointment.appointment_system.entity.SalonService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SalonServiceRepository extends JpaRepository<SalonService, Long> {
    boolean existsByName(String name);
}