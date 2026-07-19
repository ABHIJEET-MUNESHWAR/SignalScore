package com.abhijeet.signalscore.application.port.in;

import com.abhijeet.signalscore.domain.FeatureVector;
import com.abhijeet.signalscore.domain.Signal;

import java.util.List;

/** Inbound port: ingest signals and update the customer's rolling features. */
public interface SignalIngestUseCase {

    FeatureVector ingest(Signal signal);

    /** Batch ingest for throughput (parallel fold within a customer partition). */
    void ingestBatch(List<Signal> signals);
}
