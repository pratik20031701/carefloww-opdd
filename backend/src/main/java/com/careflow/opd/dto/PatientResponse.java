package com.careflow.opd.dto;

import com.careflow.opd.model.Patient;

public record PatientResponse(Long id, String name, String gender, Integer age, String phoneNumber) {
    public static PatientResponse from(Patient patient) {
        return new PatientResponse(patient.getId(), patient.getName(), patient.getGender(),
                patient.getAge(), patient.getPhoneNumber());
    }
}
