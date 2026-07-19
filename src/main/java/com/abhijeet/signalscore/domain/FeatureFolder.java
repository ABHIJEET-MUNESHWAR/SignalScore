package com.abhijeet.signalscore.domain;

/**
 * Folds a single {@link Signal} into a {@link FeatureVector}, producing a new immutable
 * vector. Pure function => trivially parallelisable and testable. This is the online
 * feature-engineering core of the engine.
 */
public final class FeatureFolder {

    private FeatureFolder() {
    }

    public static FeatureVector fold(FeatureVector prior, Signal s) {
        long income = prior.totalIncomeMinor();
        long spend = prior.totalSpendMinor();
        int incomeEvents = prior.incomeEventCount();
        int missed = prior.missedPaymentCount();
        int onTime = prior.onTimeRepaymentCount();
        long balance = prior.latestBalanceMinor();

        switch (s.type()) {
            case INCOME_CREDIT, SALARY -> { income += s.amountMinor(); incomeEvents++; }
            case BILL_PAYMENT, DISCRETIONARY_SPEND, OVERDRAFT -> spend += s.amountMinor();
            case LOAN_REPAYMENT -> { spend += s.amountMinor(); onTime++; }
            case MISSED_PAYMENT -> missed++;
            case BALANCE_SNAPSHOT -> balance = s.amountMinor();
        }

        // Incremental volatility proxy: ratio of spend to income variance surrogate.
        double volatility = income == 0 ? 1.0 : Math.abs((double) (income - spend)) / (double) income;
        volatility = Math.min(2.0, volatility);

        return new FeatureVector(prior.customerId(), income, spend, incomeEvents,
                missed, onTime, balance, volatility);
    }
}
