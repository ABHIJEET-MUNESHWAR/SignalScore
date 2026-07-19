package com.abhijeet.signalscore.infrastructure.rest;

import com.abhijeet.signalscore.application.port.in.DecisionUseCase;
import com.abhijeet.signalscore.domain.CreditOffer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DecisionController.class)
class DecisionControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    DecisionUseCase decisionUseCase;

    @Test
    void returnsApprovedDecision() throws Exception {
        when(decisionUseCase.decide(any(), anyLong(), anyString())).thenReturn(new CreditOffer(
                true, 40_000_00, 12, new BigDecimal("0.20"), 720, CreditOffer.RiskBand.B, "ok"));

        String body = """
                {"customerId":"%s","requestedMinor":5000000,"currency":"INR"}
                """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/api/v1/decisions").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.approved").value(true))
                .andExpect(jsonPath("$.band").value("B"));
    }

    @Test
    void rejectsInvalidRequest() throws Exception {
        String body = """
                {"customerId":"","requestedMinor":-1,"currency":""}
                """;
        mockMvc.perform(post("/api/v1/decisions").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }
}
