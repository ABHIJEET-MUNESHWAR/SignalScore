package com.abhijeet.signalscore.application.port.in;

import com.abhijeet.signalscore.domain.CreditOffer;

import java.util.UUID;

/** Inbound port: score a credit request from the caller (LoanForge). */
public interface DecisionUseCase {

    CreditOffer decide(UUID customerId, long requestedMinor, String currency);
}
