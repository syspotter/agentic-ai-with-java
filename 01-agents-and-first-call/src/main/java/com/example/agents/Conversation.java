package com.example.agents;

import java.util.ArrayList;
import java.util.List;

/**
 * The full message history. The model remembers nothing between calls,
 * so every request sends the whole conversation again.
 */
public final class Conversation {

    public enum Role { USER, ASSISTANT }

    public record Turn(Role role, String text) {
        public Turn {
            if (role == null) {
                throw new IllegalArgumentException("role is required");
            }
            if (text == null || text.isBlank()) {
                throw new IllegalArgumentException("text is required");
            }
        }
    }

    private final List<Turn> turns = new ArrayList<>();

    public Conversation user(String text) {
        add(Role.USER, text);
        return this;
    }

    public Conversation assistant(String text) {
        add(Role.ASSISTANT, text);
        return this;
    }

    private void add(Role role, String text) {
        Role expected = turns.isEmpty() || turns.getLast().role() == Role.ASSISTANT
                ? Role.USER
                : Role.ASSISTANT;
        if (role != expected) {
            throw new IllegalStateException("Expected a " + expected + " turn next, got " + role);
        }
        turns.add(new Turn(role, text));
    }

    public List<Turn> turns() {
        return List.copyOf(turns);
    }

    /** A request must end with a user turn: that is the turn the model answers. */
    public boolean readyToSend() {
        return !turns.isEmpty() && turns.getLast().role() == Role.USER;
    }
}
