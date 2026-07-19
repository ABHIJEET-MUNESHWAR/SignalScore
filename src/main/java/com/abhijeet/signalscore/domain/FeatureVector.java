package com.abhijeet.signalscore.domain;

import java.util.UUID;

/**
 * A rolling, immutable feature vector derived from a customer's signal stream. Each new
 * signal folds into a new vector (functional update), so the store can swap references
 * atomically without locking (CQRS read model of the signal stream).
 */
public record FeatureVector(UUID customerId, long totalIncomeMinor, long totalSpendMinor,
                            int incomeEventCount, int missedPaymentCount, int onTimeRepaymentCount,
                            long latestBalanceMinor, double cashflowVolatility) {

    public static FeatureVector empty(UUID customerId) {
        return new FeatureVector(customerId, 0, 0, 0, 0, 0, 0, 0.0);
    }

    /** Net monthly cash-flow proxy = income - spend. */
    public long netCashflowMinor() {
        return totalIncomeMinor - totalSpendMinor;
    }

    /** Income stability in [0,1]: more income events with low volatility => higher. */
    public double incomeStability() {
        if (incomeEventCount == 0) {
            return 0.0;
        }
        double countFactor = Math.min(1.0, incomeEventCount / 6.0);
        double volatilityPenalty = 1.0 / (1.0 + cashflowVolatility);
        return countFactor * volatilityPenalty;
    }

    /** Repayment reliability in [0,1]. */
    public double repaymentReliability() {
        int total = missedPaymentCount + onTimeRepaymentCount;
        if (total == 0) {
            return 0.5; // no history => neutral prior
        }
        return (double) onTimeRepaymentCount / total;
    }
}
