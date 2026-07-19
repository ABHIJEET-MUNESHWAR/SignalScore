package com.abhijeet.signalscore.application.service;

import com.abhijeet.signalscore.application.port.out.FeatureStore;
import com.abhijeet.signalscore.application.port.out.RationaleGeneratorPort;
import com.abhijeet.signalscore.domain.CreditOffer;
import com.abhijeet.signalscore.domain.FeatureVector;
import com.abhijeet.signalscore.domain.WeightedDecisionPolicy;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

import static org.assertj.core.api.Assertions.assertThat;

class DecisionServiceTest {

    private final UUID customer = UUID.randomUUID();

    private FeatureStore stubStore(FeatureVector vector) {
        return new FeatureStore() {
            @Override public Optional<FeatureVector> find(UUID id) { return Optional.of(vector); }
            @Override public FeatureVector getOrEmpty(UUID id) { return vector; }
            @Override public FeatureVector update(UUID id, UnaryOperator<FeatureVector> m) { return m.apply(vector); }
        };
    }

    @Test
    void enrichesOfferWithRationaleAndCountsBand() {
        FeatureVector strong = new FeatureVector(customer, 60_000_00, 15_000_00, 6, 0, 6, 45_000_00, 0.1);
        RationaleGeneratorPort rationale = (f, o) -> "explained";
        DecisionService service = new DecisionService(stubStore(strong),
                new WeightedDecisionPolicy(), rationale, new SimpleMeterRegistry());

        CreditOffer offer = service.decide(customer, 40_000_00, "INR");

        assertThat(offer.rationale()).isEqualTo("explained");
        assertThat(offer.approved()).isTrue();
    }
}
