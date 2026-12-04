package com.example.support;

import java.util.List;

/** The structured result the model must return for a support ticket. */
public record TicketTriage(
        Category category,
        Priority priority,
        String summary,
        List<String> orderIds,
        boolean needsHuman) {

    public enum Category { BILLING, DELIVERY, ACCOUNT, PRODUCT, OTHER }

    public enum Priority { LOW, MEDIUM, HIGH }
}
