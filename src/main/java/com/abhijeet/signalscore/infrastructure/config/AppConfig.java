package com.abhijeet.signalscore.infrastructure.config;

import com.abhijeet.signalscore.domain.DecisionPolicy;
import com.abhijeet.signalscore.domain.WeightedDecisionPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.reactive.function.client.WebClient;

/** Beans wiring: the active decision policy (Strategy) and shared HTTP client. */
@Configuration
@EnableAsync
public class AppConfig {

    /** The active decision strategy. Swap here for a challenger/ML-served policy. */
    @Bean
    public DecisionPolicy decisionPolicy() {
        return new WeightedDecisionPolicy();
    }

    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}
