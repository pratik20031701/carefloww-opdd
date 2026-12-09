package com.careflow.opd.dto;

import com.careflow.opd.model.Appointment;
import com.careflow.opd.model.AppointmentStatus;
import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id, Long patientId, String patientName, String doctorName,
        LocalDateTime appointmentDateTime, AppointmentStatus status
) {
    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(), appointment.getPatient().getId(), appointment.getPatient().getName(),
                appointment.getDoctorName(), appointment.getAppointmentDateTime(), appointment.getStatus());
    }
}
