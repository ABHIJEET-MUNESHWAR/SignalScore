package com.abhijeet.signalscore.application.service;

import com.abhijeet.signalscore.application.port.in.SignalIngestUseCase;
import com.abhijeet.signalscore.application.port.out.FeatureStore;
import com.abhijeet.signalscore.domain.FeatureFolder;
import com.abhijeet.signalscore.domain.FeatureVector;
import com.abhijeet.signalscore.domain.Signal;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Aggregates the signal stream into per-customer features. Batch ingest groups by customer
 * (the shard key) and folds each partition in parallel — high-throughput, order-preserving
 * within a customer while parallel across customers.
 */
@Service
public class FeatureAggregationService implements SignalIngestUseCase {

    private final FeatureStore featureStore;
    private final MeterRegistry meterRegistry;

    public FeatureAggregationService(FeatureStore featureStore, MeterRegistry meterRegistry) {
        this.featureStore = featureStore;
        this.meterRegistry = meterRegistry;
    }

    @Override
    public FeatureVector ingest(Signal signal) {
        meterRegistry.counter("signalscore.signals.ingested", "type", signal.type().name()).increment();
        return featureStore.update(signal.customerId(), prior -> FeatureFolder.fold(prior, signal));
    }

    @Override
    public void ingestBatch(List<Signal> signals) {
        Map<UUID, List<Signal>> byCustomer = signals.stream()
                .collect(Collectors.groupingBy(Signal::customerId));
        // Parallel across customer partitions; sequential fold preserves per-customer order.
        byCustomer.entrySet().parallelStream().forEach(entry ->
                featureStore.update(entry.getKey(), prior -> {
                    FeatureVector acc = prior;
                    for (Signal s : entry.getValue()) {
                        acc = FeatureFolder.fold(acc, s);
                    }
                    return acc;
                }));
        meterRegistry.counter("signalscore.signals.ingested.batch").increment(signals.size());
    }
}
