package com.careflow.opd.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CompleteConsultationRequest(
        @NotNull @Min(30) @Max(220) Integer pulse,
        @NotNull @DecimalMin("30.0") @DecimalMax("45.0") BigDecimal temperature,
        @NotBlank @Size(max = 1000) String notes
) {}
