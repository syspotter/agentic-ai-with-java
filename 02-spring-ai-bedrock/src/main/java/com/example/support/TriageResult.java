package com.example.support;

import java.util.List;

/** The outcome of triage: an accepted result, or the problems that sent it to a person. */
public record TriageResult(TicketTriage triage, int attempts, List<String> problems) {

    public boolean accepted() {
        return problems.isEmpty();
    }
}
