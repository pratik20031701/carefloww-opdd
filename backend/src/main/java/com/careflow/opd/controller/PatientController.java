package com.careflow.opd.controller;

import com.careflow.opd.dto.CreatePatientRequest;
import com.careflow.opd.dto.PatientResponse;
import com.careflow.opd.dto.ConsultationResponse;
import com.careflow.opd.service.OpdService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    private final OpdService opdService;

    public PatientController(OpdService opdService) {
        this.opdService = opdService;
    }

    @GetMapping
    public List<PatientResponse> list(@RequestParam(required = false) String q) {
        return opdService.listPatients(q);
    }

    @PostMapping
    public PatientResponse create(@Valid @RequestBody CreatePatientRequest request) {
        return opdService.createPatient(request);
    }

    @GetMapping("/{patientId}/consultations")
    public List<ConsultationResponse> consultations(@PathVariable Long patientId) {
        return opdService.listPatientConsultations(patientId);
    }
}
