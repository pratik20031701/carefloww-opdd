package com.careflow.opd.repository;

import com.careflow.opd.model.Consultation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {
    boolean existsByAppointment_Id(Long appointmentId);
    Optional<Consultation> findByAppointment_Id(Long appointmentId);

    @EntityGraph(attributePaths = {"appointment", "appointment.patient"})
    List<Consultation> findByAppointment_Patient_IdOrderByCompletedAtDesc(Long patientId);
}
