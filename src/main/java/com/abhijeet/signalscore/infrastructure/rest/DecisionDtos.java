package com.abhijeet.signalscore.infrastructure.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** REST DTOs for the decision API. */
public final class DecisionDtos {

    private DecisionDtos() {
    }

    public record DecisionRequest(@NotBlank String customerId,
                                  @Positive long requestedMinor,
                                  @NotBlank String currency) {
    }

    public record DecisionResponse(boolean approved, long approvedMinor, int termMonths,
                                   BigDecimal annualRate, int riskScore, String band, String rationale) {
    }
}
