package com.careflow.opd.controller;

import com.careflow.opd.dto.CompleteConsultationRequest;
import com.careflow.opd.dto.ConsultationResponse;
import com.careflow.opd.service.OpdService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {
    private final OpdService opdService;

    public ConsultationController(OpdService opdService) {
        this.opdService = opdService;
    }

    @PostMapping("/appointments/{appointmentId}")
    public ConsultationResponse complete(@PathVariable Long appointmentId,
                                         @Valid @RequestBody CompleteConsultationRequest request) {
        return opdService.completeConsultation(appointmentId, request);
    }
}
