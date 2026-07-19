package com.abhijeet.signalscore.infrastructure.ai;

import com.abhijeet.signalscore.application.port.out.RationaleGeneratorPort;
import com.abhijeet.signalscore.domain.CreditOffer;
import com.abhijeet.signalscore.domain.FeatureVector;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * GenAI adapter: asks an LLM to phrase a concise, applicant-friendly rationale for the offer.
 * Wrapped in a timeout + circuit breaker; if the model is disabled or unavailable it falls
 * back to a deterministic template so a decision is never blocked on the LLM.
 */
@Component
public class LlmRationaleAdapter implements RationaleGeneratorPort {

    private static final Logger log = LoggerFactory.getLogger(LlmRationaleAdapter.class);

    private final WebClient webClient;
    private final boolean enabled;

    public LlmRationaleAdapter(WebClient.Builder builder,
                               @Value("${signalscore.llm.base-url:http://localhost:11434}") String baseUrl,
                               @Value("${signalscore.llm.enabled:false}") boolean enabled) {
        this.webClient = builder.baseUrl(baseUrl).build();
        this.enabled = enabled;
    }

    @Override
    @TimeLimiter(name = "llm")
    @CircuitBreaker(name = "llm", fallbackMethod = "fallback")
    public String explain(FeatureVector features, CreditOffer offer) {
        if (!enabled) {
            return template(features, offer);
        }
        String prompt = buildPrompt(features, offer);
        return webClient.post()
                .uri("/api/generate")
                .bodyValue(Map.of("model", "llama3", "prompt", prompt, "stream", false))
                .retrieve()
                .bodyToMono(LlmResponse.class)
                .map(LlmResponse::response)
                .block(Duration.ofSeconds(2));
    }

    @SuppressWarnings("unused")
    private CompletableFuture<String> fallback(FeatureVector features, CreditOffer offer, Throwable t) {
        log.warn("LLM rationale unavailable ({}); using template", t.toString());
        return CompletableFuture.completedFuture(template(features, offer));
    }

    private String buildPrompt(FeatureVector f, CreditOffer o) {
        return """
                You are a credit-decisioning assistant. In two sentences, explain to an applicant
                why their request was %s. Be factual and kind. Signals: income stability %.2f,
                repayment reliability %.2f, net monthly cash-flow %d (minor units), risk band %s.
                """.formatted(o.approved() ? "approved" : "declined",
                f.incomeStability(), f.repaymentReliability(), f.netCashflowMinor(), o.band());
    }

    private String template(FeatureVector f, CreditOffer o) {
        if (o.approved()) {
            return "Approved (band %s, score %d) based on steady income signals and reliable repayments."
                    .formatted(o.band(), o.riskScore());
        }
        return "Unable to approve right now (score %d). Building a stronger cash-flow and on-time repayment history will help."
                .formatted(o.riskScore());
    }

    private record LlmResponse(String response) {}
}
