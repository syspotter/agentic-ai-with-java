package com.example.agents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import software.amazon.awssdk.regions.Region;

/** Calls the real model. Runs only with RUN_LIVE=1, and costs a fraction of a cent. */
@EnabledIfEnvironmentVariable(named = "RUN_LIVE", matches = "1")
class BedrockChatLiveTest {

    @Test
    void modelAnswersAndReportsUsage() {
        String modelId = System.getenv().getOrDefault("BEDROCK_MODEL_ID", "global.anthropic.claude-haiku-5-5");
        Region region = Region.of(System.getenv().getOrDefault("AWS_REGION", "us-east-1"));

        try (var chat = new BedrockChat(region, modelId, 2000)) {
            ChatReply reply = chat.send(
                    "Reply with exactly one word.",
                    new Conversation().user("Reply with the word pong."));

            // Model output varies, so check loosely: the word, not the exact text.
            assertTrue(reply.text().toLowerCase().contains("pong"), reply.text());
            assertEquals("end_turn", reply.stopReason());
            assertTrue(reply.inputTokens() > 0);
            assertTrue(reply.outputTokens() > 0);
        }
    }
}
