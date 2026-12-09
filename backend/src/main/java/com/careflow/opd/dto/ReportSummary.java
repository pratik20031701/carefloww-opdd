package com.careflow.opd.dto;

public record ReportSummary(
        long totalPatients,
        long totalAppointments,
        long appointmentsToday,
        long completedConsultations
) {}
