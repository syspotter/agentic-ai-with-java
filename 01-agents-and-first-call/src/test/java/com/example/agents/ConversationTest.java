package com.example.agents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ConversationTest {

    @Test
    void keepsTurnsInOrder() {
        var conversation = new Conversation()
                .user("Hi")
                .assistant("Hello!")
                .user("What is a token?");

        assertEquals(3, conversation.turns().size());
        assertEquals(Conversation.Role.ASSISTANT, conversation.turns().get(1).role());
        assertTrue(conversation.readyToSend());
    }

    @Test
    void mustStartWithUserAndAlternate() {
        assertThrows(IllegalStateException.class, () -> new Conversation().assistant("Hello!"));
        assertThrows(IllegalStateException.class, () -> new Conversation().user("Hi").user("Again"));
    }

    @Test
    void notReadyToSendAfterAssistantTurn() {
        var conversation = new Conversation().user("Hi").assistant("Hello!");
        assertFalse(conversation.readyToSend());
        assertFalse(new Conversation().readyToSend());
    }

    @Test
    void rejectsBlankText() {
        assertThrows(IllegalArgumentException.class, () -> new Conversation().user("  "));
    }

    @Test
    void turnsCannotBeChangedFromOutside() {
        var conversation = new Conversation().user("Hi");
        assertThrows(UnsupportedOperationException.class,
                () -> conversation.turns().add(new Conversation.Turn(Conversation.Role.USER, "x")));
    }
}
