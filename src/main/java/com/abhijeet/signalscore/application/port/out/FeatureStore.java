package com.abhijeet.signalscore.application.port.out;

import com.abhijeet.signalscore.domain.FeatureVector;

import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

/**
 * Outbound port for the per-customer feature store (read model). Implementations may be
 * in-memory, Redis, or a sharded store keyed by {@code customerId} (natural sharding key).
 */
public interface FeatureStore {

    Optional<FeatureVector> find(UUID customerId);

    FeatureVector getOrEmpty(UUID customerId);

    /** Atomically apply a functional update to a customer's vector (lock-free CAS loop). */
    FeatureVector update(UUID customerId, UnaryOperator<FeatureVector> mutator);
}
