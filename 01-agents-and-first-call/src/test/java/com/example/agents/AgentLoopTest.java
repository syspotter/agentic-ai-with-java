package com.example.agents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

class AgentLoopTest {

    private final Map<String, Function<String, String>> tools =
            Map.of("orderStatus", orderId -> orderId.equals("1042") ? "SHIPPED" : "NOT_FOUND");

    @Test
    void usesToolThenAnswers() {
        List<List<String>> seen = new ArrayList<>();
        AgentLoop.Model scripted = (goal, observations) -> {
            seen.add(observations);
            return observations.isEmpty()
                    ? new AgentLoop.UseTool("orderStatus", "1042")
                    : new AgentLoop.Answer("Order 1042 is " + observations.getLast().split("-> ")[1]);
        };

        String answer = new AgentLoop(scripted, tools, 5).run("Where is order 1042?");

        assertEquals("Order 1042 is SHIPPED", answer);
        assertEquals(List.of(List.of(), List.of("orderStatus(1042) -> SHIPPED")), seen);
    }

    @Test
    void unknownToolBecomesAnObservationNotACrash() {
        List<String> lastSeen = new ArrayList<>();
        AgentLoop.Model scripted = (goal, observations) -> {
            if (observations.isEmpty()) {
                return new AgentLoop.UseTool("refund", "1042");
            }
            lastSeen.addAll(observations);
            return new AgentLoop.Answer("I cannot issue refunds.");
        };

        String answer = new AgentLoop(scripted, tools, 5).run("Refund order 1042");

        assertEquals("I cannot issue refunds.", answer);
        assertTrue(lastSeen.getFirst().contains("unknown tool 'refund'"));
    }

    @Test
    void stopsAfterMaxSteps() {
        AgentLoop.Model neverDone = (goal, observations) -> new AgentLoop.UseTool("orderStatus", "1042");

        var error = assertThrows(IllegalStateException.class,
                () -> new AgentLoop(neverDone, tools, 3).run("Where is order 1042?"));
        assertEquals("No answer after 3 steps", error.getMessage());
    }
}
