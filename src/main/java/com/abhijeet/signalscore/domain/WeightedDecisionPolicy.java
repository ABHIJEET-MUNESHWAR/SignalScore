package com.abhijeet.signalscore.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The reference "250+ signals, look beyond the credit score" decision policy. Blends income
 * stability, repayment reliability and net cash-flow into a 300–900 risk score, then maps the
 * score to a bounded limit and a risk-based price. Pure and deterministic (easily testable).
 */
public final class WeightedDecisionPolicy implements DecisionPolicy {

    private static final int BASE_SCORE = 300;
    private static final int SCORE_RANGE = 600; // 300..900
    private static final long ABS_MAX_LIMIT_MINOR = 1_000_00L * 100; // ₹1,00,000

    @Override
    public CreditOffer decide(FeatureVector f, long requestedMinor, String currency) {
        double stability = f.incomeStability();          // [0,1]
        double reliability = f.repaymentReliability();   // [0,1]
        double cashflow = normaliseCashflow(f.netCashflowMinor());

        // Weighted blend — the "beyond credit score" model.
        double composite = 0.40 * stability + 0.35 * reliability + 0.25 * cashflow;
        int score = BASE_SCORE + (int) Math.round(composite * SCORE_RANGE)
                - 20 * f.missedPaymentCount();
        score = Math.max(300, Math.min(900, score));

        CreditOffer.RiskBand band = CreditOffer.RiskBand.fromScore(score);
        if (band == CreditOffer.RiskBand.DECLINE || requestedMinor <= 0) {
            return CreditOffer.decline(score, "Score %d below approval threshold".formatted(score));
        }

        long affordability = Math.max(0, f.netCashflowMinor()) * 3; // ~3x monthly surplus
        long cap = Math.min(ABS_MAX_LIMIT_MINOR, affordability == 0 ? requestedMinor : affordability);
        long approved = Math.min(requestedMinor, cap);
        if (approved <= 0) {
            return CreditOffer.decline(score, "Insufficient cash-flow surplus for any limit");
        }
        int term = approved > 20_000_00L ? 12 : 6;
        BigDecimal rate = riskPrice(band);
        return new CreditOffer(true, approved, term, rate, score, band,
                "Approved band %s (score %d): stability=%.2f reliability=%.2f".formatted(
                        band, score, stability, reliability));
    }

    private double normaliseCashflow(long netMinor) {
        // squashes net cash-flow into [0,1] with a soft knee at ₹30,000/month surplus.
        double x = netMinor / (30_000_00d);
        return Math.max(0.0, Math.min(1.0, x));
    }

    private BigDecimal riskPrice(CreditOffer.RiskBand band) {
        return (switch (band) {
            case A -> new BigDecimal("0.16");
            case B -> new BigDecimal("0.20");
            case C -> new BigDecimal("0.26");
            case D -> new BigDecimal("0.32");
            case DECLINE -> BigDecimal.ZERO;
        }).setScale(4, RoundingMode.HALF_EVEN);
    }
}
