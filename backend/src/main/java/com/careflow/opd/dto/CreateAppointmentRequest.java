package com.careflow.opd.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record CreateAppointmentRequest(
        @NotNull Long patientId,
        @NotBlank @Size(max = 120) String doctorName,
        @NotNull @FutureOrPresent LocalDateTime appointmentDateTime
) {}
