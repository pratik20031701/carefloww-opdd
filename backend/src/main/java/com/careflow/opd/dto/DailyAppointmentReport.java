package com.careflow.opd.dto;

import java.time.LocalDate;

public record DailyAppointmentReport(
        LocalDate date,
        long totalAppointments,
        long bookedAppointments,
        long completedAppointments
) {}
