package com.careflow.opd.dto;

import jakarta.validation.Validation;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestValidationTest {
    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void acceptsValidPatientRequest() {
        var request = new CreatePatientRequest("Avery Patient", "Female", 35, "555-0101");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectsInvalidPatientFields() {
        var request = new CreatePatientRequest("", "Unknown", 126, "x");

        assertTrue(paths(validator.validate(request)).containsAll(Set.of("name", "gender", "age", "phoneNumber")));
    }

    @Test
    void acceptsValidAppointmentRequest() {
        var request = new CreateAppointmentRequest(41L, "Doctor", LocalDateTime.now().plusDays(1));

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectsMissingAndPastAppointmentFields() {
        var request = new CreateAppointmentRequest(null, " ", LocalDateTime.now().minusDays(1));

        assertTrue(paths(validator.validate(request))
                .containsAll(Set.of("patientId", "doctorName", "appointmentDateTime")));
    }

    @Test
    void acceptsValidConsultationRequest() {
        var request = new CompleteConsultationRequest(72, new BigDecimal("36.8"), "Follow-up advised.");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectsOutOfRangeConsultationValues() {
        var request = new CompleteConsultationRequest(221, new BigDecimal("45.1"), "");

        assertTrue(paths(validator.validate(request)).containsAll(Set.of("pulse", "temperature", "notes")));
    }

    private static <T> Set<String> paths(Set<ConstraintViolation<T>> violations) {
        return violations.stream().map(violation -> violation.getPropertyPath().toString()).collect(Collectors.toSet());
    }
}
