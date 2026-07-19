package com.abhijeet.signalscore.domain;

import java.math.BigDecimal;

/**
 * The engine's verdict for a credit request: whether to approve, the bounded principal/limit,
 * price and term, plus a risk score and band. Immutable and self-validating.
 */
public record CreditOffer(boolean approved, long approvedMinor, int termMonths,
                          BigDecimal annualRate, int riskScore, RiskBand band, String rationale) {

    public enum RiskBand {
        A, B, C, D, DECLINE;

        public static RiskBand fromScore(int score) {
            if (score >= 800) return A;
            if (score >= 700) return B;
            if (score >= 600) return C;
            if (score >= 500) return D;
            return DECLINE;
        }
    }

    public static CreditOffer decline(int riskScore, String rationale) {
        return new CreditOffer(false, 0, 0, BigDecimal.ZERO, riskScore, RiskBand.DECLINE, rationale);
    }
}
