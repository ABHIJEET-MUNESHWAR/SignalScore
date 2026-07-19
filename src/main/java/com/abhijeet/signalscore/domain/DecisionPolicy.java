package com.abhijeet.signalscore.domain;

/**
 * Strategy for turning a customer's {@link FeatureVector} into a {@link CreditOffer}.
 * Multiple policies (heuristic, ML-served, champion/challenger) can coexist behind this
 * interface, selected at runtime — Open/Closed and Strategy pattern.
 */
@FunctionalInterface
public interface DecisionPolicy {

    /**
     * @param features the rolling features for the customer
     * @param requestedMinor the requested amount in minor units
     * @return an approve/decline offer
     */
    CreditOffer decide(FeatureVector features, long requestedMinor, String currency);
}
