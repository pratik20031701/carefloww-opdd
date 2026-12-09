package com.careflow.opd.dto;

import com.careflow.opd.model.Consultation;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ConsultationResponse(
        Long id, Long appointmentId, Long patientId, String patientName,
        String doctorName, LocalDateTime appointmentDateTime, Integer pulse,
        BigDecimal temperature, String notes, LocalDateTime completedAt
) {
    public static ConsultationResponse from(Consultation consultation) {
        var appointment = consultation.getAppointment();
        return new ConsultationResponse(
                consultation.getId(), appointment.getId(), appointment.getPatient().getId(),
                appointment.getPatient().getName(), appointment.getDoctorName(),
                appointment.getAppointmentDateTime(), consultation.getPulse(),
                consultation.getTemperature(), consultation.getNotes(), consultation.getCompletedAt());
    }
}
