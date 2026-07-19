package com.abhijeet.signalscore.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class FeatureFolderTest {

    private final UUID customer = UUID.randomUUID();

    private Signal signal(Signal.SignalType type, long amount) {
        return new Signal(customer, type, amount, "INR", Instant.now());
    }

    @Test
    void accumulatesIncomeAndSpend() {
        FeatureVector v = FeatureVector.empty(customer);
        v = FeatureFolder.fold(v, signal(Signal.SignalType.SALARY, 50_000_00));
        v = FeatureFolder.fold(v, signal(Signal.SignalType.BILL_PAYMENT, 10_000_00));
        assertThat(v.totalIncomeMinor()).isEqualTo(50_000_00);
        assertThat(v.totalSpendMinor()).isEqualTo(10_000_00);
        assertThat(v.incomeEventCount()).isEqualTo(1);
        assertThat(v.netCashflowMinor()).isEqualTo(40_000_00);
    }

    @Test
    void tracksRepaymentReliability() {
        FeatureVector v = FeatureVector.empty(customer);
        v = FeatureFolder.fold(v, signal(Signal.SignalType.LOAN_REPAYMENT, 5_000_00));
        v = FeatureFolder.fold(v, signal(Signal.SignalType.MISSED_PAYMENT, 0));
        assertThat(v.onTimeRepaymentCount()).isEqualTo(1);
        assertThat(v.missedPaymentCount()).isEqualTo(1);
        assertThat(v.repaymentReliability()).isEqualTo(0.5);
    }

    @Test
    void balanceSnapshotSetsLatestBalance() {
        FeatureVector v = FeatureFolder.fold(FeatureVector.empty(customer),
                signal(Signal.SignalType.BALANCE_SNAPSHOT, 12_345));
        assertThat(v.latestBalanceMinor()).isEqualTo(12_345);
    }
}
