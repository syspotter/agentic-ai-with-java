package com.example.support;

import java.util.List;

/** Anything that can turn a ticket into a TicketTriage: the real model, or a fake in tests. */
@FunctionalInterface
public interface TriageModel {

    /**
     * @param problems what was wrong with the previous attempt, or an empty list on the first try
     */
    TicketTriage classify(String ticketText, List<String> problems);
}
