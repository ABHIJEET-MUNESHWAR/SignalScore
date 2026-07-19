package com.abhijeet.signalscore.infrastructure.rest;

import com.abhijeet.signalscore.application.port.in.SignalIngestUseCase;
import com.abhijeet.signalscore.application.port.out.FeatureStore;
import com.abhijeet.signalscore.domain.FeatureVector;
import com.abhijeet.signalscore.domain.Signal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

/** Read model + manual signal ingest endpoints (ops / testing). */
@RestController
@RequestMapping("/api/v1/customers")
public class FeaturesController {

    private final FeatureStore featureStore;
    private final SignalIngestUseCase ingestUseCase;

    public FeaturesController(FeatureStore featureStore, SignalIngestUseCase ingestUseCase) {
        this.featureStore = featureStore;
        this.ingestUseCase = ingestUseCase;
    }

    @GetMapping("/{customerId}/features")
    public ResponseEntity<FeatureVector> features(@PathVariable String customerId) {
        return featureStore.find(UUID.fromString(customerId))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{customerId}/signals")
    public FeatureVector ingest(@PathVariable String customerId,
                                @Valid @RequestBody SignalRequest req) {
        Signal signal = new Signal(UUID.fromString(customerId), req.type(),
                req.amountMinor(), req.currency(), Instant.now());
        return ingestUseCase.ingest(signal);
    }

    public record SignalRequest(Signal.SignalType type, long amountMinor, String currency) {
    }
}
