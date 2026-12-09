package com.careflow.opd.controller;

import com.careflow.opd.dto.AppointmentResponse;
import com.careflow.opd.dto.CreateAppointmentRequest;
import com.careflow.opd.service.OpdService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final OpdService opdService;

    public AppointmentController(OpdService opdService) {
        this.opdService = opdService;
    }

    @GetMapping
    public List<AppointmentResponse> list() {
        return opdService.listAppointments();
    }

    @GetMapping("/today")
    public List<AppointmentResponse> today() {
        return opdService.listTodaysAppointments();
    }

    @PostMapping
    public AppointmentResponse create(@Valid @RequestBody CreateAppointmentRequest request) {
        return opdService.createAppointment(request);
    }
}
