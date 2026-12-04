package com.example.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Calls the real model through Spring AI. Runs only with RUN_LIVE=1. */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "RUN_LIVE", matches = "1")
class TriageLiveTest {

    @Autowired
    TriageService triageService;

    @Autowired
    SupportAnswers supportAnswers;

    @Test
    void triagesABillingTicket() {
        TriageResult result = triageService.triage("I was charged twice for order 10423. Please refund it.");

        assertTrue(result.accepted(), result.problems().toString());
        assertEquals(TicketTriage.Category.BILLING, result.triage().category());
        assertEquals(List.of("10423"), result.triage().orderIds());
    }

    @Test
    void answersAQuestion() {
        String answer = supportAnswers.answer("What kinds of products do you sell?");

        assertTrue(answer != null && !answer.isBlank());
    }
}
