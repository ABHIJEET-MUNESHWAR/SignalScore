package com.abhijeet.signalscore.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class WeightedDecisionPolicyTest {

    private final WeightedDecisionPolicy policy = new WeightedDecisionPolicy();
    private final UUID customer = UUID.randomUUID();

    @Test
    void approvesStrongProfileWithBoundedLimit() {
        FeatureVector strong = new FeatureVector(customer, 60_000_00, 20_000_00, 6, 0, 6, 40_000_00, 0.1);
        CreditOffer offer = policy.decide(strong, 50_000_00, "INR");
        assertThat(offer.approved()).isTrue();
        assertThat(offer.approvedMinor()).isLessThanOrEqualTo(50_000_00);
        assertThat(offer.riskScore()).isBetween(300, 900);
        assertThat(offer.band()).isIn(CreditOffer.RiskBand.A, CreditOffer.RiskBand.B, CreditOffer.RiskBand.C);
    }

    @Test
    void declinesThinFileWithMissedPayments() {
        FeatureVector weak = new FeatureVector(customer, 5_000_00, 6_000_00, 1, 4, 0, 0, 1.5);
        CreditOffer offer = policy.decide(weak, 50_000_00, "INR");
        assertThat(offer.approved()).isFalse();
        assertThat(offer.band()).isEqualTo(CreditOffer.RiskBand.DECLINE);
    }

    @Test
    void declinesNonPositiveRequest() {
        FeatureVector v = new FeatureVector(customer, 60_000_00, 10_000_00, 6, 0, 6, 0, 0.1);
        assertThat(policy.decide(v, 0, "INR").approved()).isFalse();
    }

    @Test
    void riskBandMapsFromScore() {
        assertThat(CreditOffer.RiskBand.fromScore(850)).isEqualTo(CreditOffer.RiskBand.A);
        assertThat(CreditOffer.RiskBand.fromScore(450)).isEqualTo(CreditOffer.RiskBand.DECLINE);
    }
}
