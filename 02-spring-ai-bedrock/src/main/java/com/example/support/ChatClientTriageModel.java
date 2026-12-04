package com.example.support;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

/** The real TriageModel: Spring AI turns the model's JSON into a TicketTriage record. */
@Component
public class ChatClientTriageModel implements TriageModel {

    private static final String SYSTEM_PROMPT = """
            You triage customer support tickets for an online shop.
            Choose exactly one category and one priority.
            HIGH priority: the customer was charged wrongly, or cannot use a product they paid for.
            LOW priority: a general question or a minor issue.
            Set needsHuman to true if the customer asks for a refund, is angry, or the request is unclear.
            Copy order ids exactly as they appear in the ticket. Never invent one:
            if the ticket has no order id, return an empty list.
            Write the summary as one sentence of at most 200 characters.
            """;

    private final ChatClient chatClient;

    public ChatClientTriageModel(ChatClient.Builder builder) {
        this.chatClient = builder.defaultSystem(SYSTEM_PROMPT).build();
    }

    @Override
    public TicketTriage classify(String ticketText, List<String> problems) {
        String feedback = problems.isEmpty()
                ? ""
                : "Your previous answer had these problems. Fix them:\n- " + String.join("\n- ", problems);

        return chatClient.prompt()
                .user(u -> u
                        .text("""
                                Ticket:
                                {ticket}

                                {feedback}""")
                        .param("ticket", ticketText)
                        .param("feedback", feedback))
                .call()
                .entity(TicketTriage.class, spec -> spec.validateSchema());
    }
}
