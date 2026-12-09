package com.careflow.opd.controller;

import com.careflow.opd.dto.DailyAppointmentReport;
import com.careflow.opd.dto.ReportSummary;
import com.careflow.opd.service.OpdService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final OpdService opdService;

    public ReportController(OpdService opdService) {
        this.opdService = opdService;
    }

    @GetMapping("/summary")
    public ReportSummary summary() {
        return opdService.getReportSummary();
    }

    @GetMapping("/daily-appointments")
    public DailyAppointmentReport dailyAppointments(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return opdService.getDailyAppointmentReport(date);
    }
}
