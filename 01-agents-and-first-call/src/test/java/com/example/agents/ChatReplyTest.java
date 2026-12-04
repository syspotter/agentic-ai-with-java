package com.example.agents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ChatReplyTest {

    @Test
    void costUsesSeparateInputAndOutputPrices() {
        // Example prices only: always check the Bedrock pricing page.
        var reply = new ChatReply("text", "end_turn", 2_000, 500, 900);

        double cost = reply.costInDollars(1.00, 5.00);

        // 2,000 input tokens at $1 per million + 500 output tokens at $5 per million
        assertEquals(0.0045, cost, 1e-12);
        assertEquals(2_500, reply.totalTokens());
    }

    @Test
    void detectsReplyCutOffByMaxTokens() {
        assertTrue(new ChatReply("partial", "max_tokens", 10, 2000, 5000).wasCutOff());
        assertFalse(new ChatReply("done", "end_turn", 10, 20, 500).wasCutOff());
    }
}
