package com.careflow.opd.repository;

import com.careflow.opd.model.Appointment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    @EntityGraph(attributePaths = "patient")
    List<Appointment> findAllByOrderByAppointmentDateTimeDesc();

    @EntityGraph(attributePaths = "patient")
    List<Appointment> findByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThanOrderByAppointmentDateTimeAsc(
            LocalDateTime start, LocalDateTime end);
}
