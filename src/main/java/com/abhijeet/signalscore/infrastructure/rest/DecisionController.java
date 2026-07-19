package com.abhijeet.signalscore.infrastructure.rest;

import com.abhijeet.signalscore.application.port.in.DecisionUseCase;
import com.abhijeet.signalscore.domain.CreditOffer;
import com.abhijeet.signalscore.infrastructure.rest.DecisionDtos.DecisionRequest;
import com.abhijeet.signalscore.infrastructure.rest.DecisionDtos.DecisionResponse;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST decision endpoint consumed by LoanForge. REST (not GraphQL) is appropriate here — the
 * service exposes a small, fixed set of machine-to-machine endpoints (&lt; 5), not a rich
 * client-facing graph. Guarded by a rate limiter to shed load under a decision storm.
 */
@RestController
@RequestMapping("/api/v1/decisions")
public class DecisionController {

    private final DecisionUseCase decisionUseCase;

    public DecisionController(DecisionUseCase decisionUseCase) {
        this.decisionUseCase = decisionUseCase;
    }

    @PostMapping
    @RateLimiter(name = "decision-api")
    public DecisionResponse decide(@Valid @RequestBody DecisionRequest request) {
        CreditOffer offer = decisionUseCase.decide(
                UUID.fromString(request.customerId()), request.requestedMinor(), request.currency());
        return new DecisionResponse(offer.approved(), offer.approvedMinor(), offer.termMonths(),
                offer.annualRate(), offer.riskScore(), offer.band().name(), offer.rationale());
    }
}
