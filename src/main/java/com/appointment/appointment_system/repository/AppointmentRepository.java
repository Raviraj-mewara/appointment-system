package com.appointment.appointment_system.repository;

import com.appointment.appointment_system.entity.Appointment;
import com.appointment.appointment_system.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // fetch all appointments for a staff on a given date
    List<Appointment> findByStaffIdAndAppointmentDateAndStatusNot(
            Long staffId,
            LocalDate date,
            AppointmentStatus status
    );

    // fetch all appointments for a given date
    List<Appointment> findByAppointmentDate(LocalDate date);

    // check slot overlap for same staff
    @Query("SELECT COUNT(a) > 0 FROM Appointment a " +
            "WHERE a.staff.id = :staffId " +
            "AND a.appointmentDate = :date " +
            "AND a.status != 'CANCELLED' " +
            "AND a.startTime < :endTime " +
            "AND a.endTime > :startTime")
    boolean existsOverlappingAppointment(
            @Param("staffId") Long staffId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );
}