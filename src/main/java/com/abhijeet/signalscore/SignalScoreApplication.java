package com.abhijeet.signalscore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SignalScore — a real-time financial-signals credit decision engine.
 *
 * <p>Consumes bank-linking / transaction signal events from Kafka, maintains rolling
 * per-customer feature vectors, and serves bounded credit offers to LoanForge over REST.
 * The decision policy is a pluggable Strategy; an LLM adapter generates human-readable
 * rationales (GenAI) behind a resilient port with a deterministic fallback.
 */
@SpringBootApplication
public class SignalScoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(SignalScoreApplication.class, args);
    }
}
