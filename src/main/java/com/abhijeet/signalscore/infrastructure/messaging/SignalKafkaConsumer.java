package com.abhijeet.signalscore.infrastructure.messaging;

import com.abhijeet.signalscore.application.port.in.SignalIngestUseCase;
import com.abhijeet.signalscore.domain.Signal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Kafka consumer for the raw signal stream. Consumes in batches for throughput and delegates
 * to the batch ingest use case (parallel fold across customer partitions).
 */
@Component
public class SignalKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(SignalKafkaConsumer.class);

    private final SignalIngestUseCase ingestUseCase;

    public SignalKafkaConsumer(SignalIngestUseCase ingestUseCase) {
        this.ingestUseCase = ingestUseCase;
    }

    @KafkaListener(topics = "${signalscore.topics.signals:signals.raw}",
            groupId = "signalscore", batch = "true")
    public void onSignals(List<Signal> signals) {
        if (signals.isEmpty()) {
            return;
        }
        ingestUseCase.ingestBatch(signals);
        log.debug("Ingested batch of {} signals", signals.size());
    }
}
