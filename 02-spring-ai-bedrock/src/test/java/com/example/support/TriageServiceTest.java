package com.example.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.support.TicketTriage.Category;
import com.example.support.TicketTriage.Priority;

class TriageServiceTest {

    private static final String TICKET = "I was charged twice for order 10423.";
    private static final TicketTriage GOOD = new TicketTriage(Category.BILLING, Priority.HIGH,
            "Customer was charged twice for order 10423.", List.of("10423"), true);
    private static final TicketTriage INVENTED_ID = new TicketTriage(Category.BILLING, Priority.HIGH,
            "Customer was charged twice.", List.of("99999"), true);

    @Test
    void acceptsAGoodFirstAnswer() {
        TriageResult result = new TriageService((ticket, problems) -> GOOD, new TriageRules(), 2).triage(TICKET);

        assertTrue(result.accepted());
        assertEquals(1, result.attempts());
        assertEquals(GOOD, result.triage());
    }

    @Test
    void retriesWithTheProblemsAndAcceptsTheFix() {
        List<List<String>> feedbackSeen = new ArrayList<>();
        TriageModel model = (ticket, problems) -> {
            feedbackSeen.add(problems);
            return problems.isEmpty() ? INVENTED_ID : GOOD;
        };

        TriageResult result = new TriageService(model, new TriageRules(), 2).triage(TICKET);

        assertTrue(result.accepted());
        assertEquals(2, result.attempts());
        assertEquals(List.of(List.of(), List.of("order id '99999' does not appear in the ticket")), feedbackSeen);
    }

    @Test
    void givesUpAfterMaxAttemptsAndReturnsTheProblems() {
        TriageResult result = new TriageService((ticket, problems) -> INVENTED_ID, new TriageRules(), 2).triage(TICKET);

        assertFalse(result.accepted());
        assertEquals(2, result.attempts());
        assertEquals(List.of("order id '99999' does not appear in the ticket"), result.problems());
    }

    @Test
    void treatsAFailedCallAsAProblemAndRetries() {
        List<List<String>> feedbackSeen = new ArrayList<>();
        TriageModel model = (ticket, problems) -> {
            feedbackSeen.add(problems);
            if (problems.isEmpty()) {
                throw new IllegalStateException("not valid JSON");
            }
            return GOOD;
        };

        TriageResult result = new TriageService(model, new TriageRules(), 2).triage(TICKET);

        assertTrue(result.accepted());
        assertEquals(List.of("the response could not be used: not valid JSON"), feedbackSeen.get(1));
    }
}
