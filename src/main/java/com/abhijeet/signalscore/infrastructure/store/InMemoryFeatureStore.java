package com.abhijeet.signalscore.infrastructure.store;

import com.abhijeet.signalscore.application.port.out.FeatureStore;
import com.abhijeet.signalscore.domain.FeatureVector;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

/**
 * Lock-free in-memory feature store using {@link ConcurrentHashMap#compute}. Keyed by
 * customer id — the natural shard key — so this adapter can be swapped for Redis/Postgres
 * partitioned by the same key without touching the domain or application layers.
 */
@Component
public class InMemoryFeatureStore implements FeatureStore {

    private final ConcurrentHashMap<UUID, FeatureVector> store = new ConcurrentHashMap<>();

    @Override
    public Optional<FeatureVector> find(UUID customerId) {
        return Optional.ofNullable(store.get(customerId));
    }

    @Override
    public FeatureVector getOrEmpty(UUID customerId) {
        return store.getOrDefault(customerId, FeatureVector.empty(customerId));
    }

    @Override
    public FeatureVector update(UUID customerId, UnaryOperator<FeatureVector> mutator) {
        return store.compute(customerId, (id, prior) ->
                mutator.apply(prior == null ? FeatureVector.empty(id) : prior));
    }
}
