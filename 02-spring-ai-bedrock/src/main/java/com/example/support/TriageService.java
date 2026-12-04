package com.example.support;

import java.util.List;

/**
 * Asks the model for a triage, checks it against the business rules, and retries
 * with the problems listed. After maxAttempts it gives up and returns the problems,
 * so the caller can send the ticket to a person instead of trusting a bad answer.
 */
public final class TriageService {

    private final TriageModel model;
    private final TriageRules rules;
    private final int maxAttempts;

    public TriageService(TriageModel model, TriageRules rules, int maxAttempts) {
        this.model = model;
        this.rules = rules;
        this.maxAttempts = maxAttempts;
    }

    public TriageResult triage(String ticketText) {
        List<String> problems = List.of();
        TicketTriage last = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                last = model.classify(ticketText, problems);
                problems = rules.check(last, ticketText);
            } catch (RuntimeException e) {
                // Unparseable output or a failed call: record it and try again.
                problems = List.of("the response could not be used: " + e.getMessage());
            }
            if (problems.isEmpty()) {
                return new TriageResult(last, attempt, List.of());
            }
        }
        return new TriageResult(last, maxAttempts, problems);
    }
}
