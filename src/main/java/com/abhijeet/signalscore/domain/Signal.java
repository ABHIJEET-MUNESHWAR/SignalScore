package com.abhijeet.signalscore.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * A single real-time financial signal emitted by bank-linking / transaction feeds.
 * The engine ingests millions of these to build a live picture of a customer's cash flow.
 */
public record Signal(UUID customerId, SignalType type, long amountMinor, String currency,
                     Instant occurredAt) {

    public Signal {
        if (amountMinor < 0) {
            throw new IllegalArgumentException("amountMinor must be >= 0");
        }
    }

    public enum SignalType {
        INCOME_CREDIT,
        SALARY,
        BILL_PAYMENT,
        LOAN_REPAYMENT,
        MISSED_PAYMENT,
        OVERDRAFT,
        DISCRETIONARY_SPEND,
        BALANCE_SNAPSHOT
    }
}
