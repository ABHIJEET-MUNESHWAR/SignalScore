package com.abhijeet.signalscore.application.service;

import com.abhijeet.signalscore.application.port.in.DecisionUseCase;
import com.abhijeet.signalscore.application.port.out.FeatureStore;
import com.abhijeet.signalscore.application.port.out.RationaleGeneratorPort;
import com.abhijeet.signalscore.domain.CreditOffer;
import com.abhijeet.signalscore.domain.DecisionPolicy;
import com.abhijeet.signalscore.domain.FeatureVector;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Decision use-case implementation. Reads the customer's live features, applies the pluggable
 * {@link DecisionPolicy}, then enriches the offer with a GenAI rationale. Emits a risk-band
 * metric for monitoring approval mix.
 */
@Service
public class DecisionService implements DecisionUseCase {

    private static final Logger log = LoggerFactory.getLogger(DecisionService.class);

    private final FeatureStore featureStore;
    private final DecisionPolicy policy;
    private final RationaleGeneratorPort rationaleGenerator;
    private final MeterRegistry meterRegistry;

    public DecisionService(FeatureStore featureStore, DecisionPolicy policy,
                           RationaleGeneratorPort rationaleGenerator, MeterRegistry meterRegistry) {
        this.featureStore = featureStore;
        this.policy = policy;
        this.rationaleGenerator = rationaleGenerator;
        this.meterRegistry = meterRegistry;
    }

    @Override
    @Timed(value = "signalscore.decide", description = "Time to produce a credit decision")
    public CreditOffer decide(UUID customerId, long requestedMinor, String currency) {
        FeatureVector features = featureStore.getOrEmpty(customerId);
        CreditOffer offer = policy.decide(features, requestedMinor, currency);
        String rationale = rationaleGenerator.explain(features, offer);
        CreditOffer enriched = new CreditOffer(offer.approved(), offer.approvedMinor(),
                offer.termMonths(), offer.annualRate(), offer.riskScore(), offer.band(), rationale);
        meterRegistry.counter("signalscore.decisions", "band", enriched.band().name()).increment();
        log.info("Decision for {}: approved={} band={} score={}",
                customerId, enriched.approved(), enriched.band(), enriched.riskScore());
        return enriched;
    }
}
