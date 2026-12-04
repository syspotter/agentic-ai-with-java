package com.example.support;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Business rules the model's output must meet. A JSON schema can check the shape;
 * only your code can check that the values make sense for this ticket.
 */
public final class TriageRules {

    private static final Pattern ORDER_ID = Pattern.compile("\\d{4,6}");
    private static final int MAX_SUMMARY_LENGTH = 200;

    public List<String> check(TicketTriage triage, String ticketText) {
        List<String> problems = new ArrayList<>();
        if (triage.category() == null) {
            problems.add("category is missing");
        }
        if (triage.priority() == null) {
            problems.add("priority is missing");
        }
        if (triage.summary() == null || triage.summary().isBlank()) {
            problems.add("summary is empty");
        } else if (triage.summary().length() > MAX_SUMMARY_LENGTH) {
            problems.add("summary is longer than " + MAX_SUMMARY_LENGTH + " characters");
        }
        List<String> orderIds = triage.orderIds() == null ? List.of() : triage.orderIds();
        for (String id : orderIds) {
            if (!ORDER_ID.matcher(id).matches()) {
                problems.add("order id '" + id + "' is not 4 to 6 digits");
            } else if (!ticketText.contains(id)) {
                problems.add("order id '" + id + "' does not appear in the ticket");
            }
        }
        return problems;
    }
}
