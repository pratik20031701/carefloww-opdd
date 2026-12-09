package com.careflow.opd.dto;

import jakarta.validation.constraints.*;

public record CreatePatientRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Pattern(regexp = "Male|Female|Other") String gender,
        @NotNull @Min(0) @Max(125) Integer age,
        @NotBlank @Pattern(regexp = "[0-9+() -]{7,20}") String phoneNumber
) {}
