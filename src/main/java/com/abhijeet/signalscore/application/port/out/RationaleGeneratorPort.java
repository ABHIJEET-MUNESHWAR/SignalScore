package com.abhijeet.signalscore.application.port.out;

import com.abhijeet.signalscore.domain.CreditOffer;
import com.abhijeet.signalscore.domain.FeatureVector;

/**
 * Outbound port to a generative-AI rationale writer. Given the computed features and the
 * policy offer, it produces a concise, human-readable explanation for the applicant and for
 * audit. Abstracted so the LLM provider (or an agentic explainer) is a swappable adapter.
 */
public interface RationaleGeneratorPort {

    String explain(FeatureVector features, CreditOffer offer);
}
