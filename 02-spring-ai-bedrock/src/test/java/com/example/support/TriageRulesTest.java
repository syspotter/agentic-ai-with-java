package com.example.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.support.TicketTriage.Category;
import com.example.support.TicketTriage.Priority;

class TriageRulesTest {

    private static final String TICKET = "I was charged twice for order 10423.";
    private final TriageRules rules = new TriageRules();

    @Test
    void acceptsAValidTriage() {
        var triage = new TicketTriage(Category.BILLING, Priority.HIGH,
                "Customer was charged twice for order 10423.", List.of("10423"), true);

        assertEquals(List.of(), rules.check(triage, TICKET));
    }

    @Test
    void rejectsAnOrderIdThatIsNotInTheTicket() {
        var triage = new TicketTriage(Category.BILLING, Priority.HIGH,
                "Charged twice.", List.of("10424"), true);

        assertEquals(List.of("order id '10424' does not appear in the ticket"), rules.check(triage, TICKET));
    }

    @Test
    void rejectsBadlyFormattedOrderIds() {
        var triage = new TicketTriage(Category.BILLING, Priority.HIGH,
                "Charged twice.", List.of("#10423"), true);

        assertEquals(List.of("order id '#10423' is not 4 to 6 digits"), rules.check(triage, TICKET));
    }

    @Test
    void reportsEveryMissingOrLongField() {
        var triage = new TicketTriage(null, null, "x".repeat(201), null, false);

        List<String> problems = rules.check(triage, TICKET);

        assertEquals(3, problems.size());
        assertTrue(problems.contains("category is missing"));
        assertTrue(problems.contains("priority is missing"));
        assertTrue(problems.contains("summary is longer than 200 characters"));
    }
}
