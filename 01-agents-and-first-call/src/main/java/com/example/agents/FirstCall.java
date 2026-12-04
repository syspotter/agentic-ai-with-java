package com.example.agents;

import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.regions.Region;

public class FirstCall {

    public static void main(String[] args) {
        String modelId = System.getenv().getOrDefault("BEDROCK_MODEL_ID", "global.anthropic.claude-haiku-5-5");
        Region region = Region.of(System.getenv().getOrDefault("AWS_REGION", "us-east-1"));
        String system = "You are a concise assistant for Java developers. Answer in plain text, no markdown.";

        try (var chat = new BedrockChat(region, modelId, 2000)) {
            var conversation = new Conversation()
                    .user("In two sentences, what is the difference between a chatbot and an AI agent?");

            ChatReply first = chat.send(system, conversation);
            print(first);

            // The model keeps no memory between calls. To ask a follow-up,
            // add its answer to the history and send everything again.
            conversation.assistant(first.text())
                    .user("Give one example of each that a Java backend team might build.");

            ChatReply second = chat.send(system, conversation);
            print(second);
        } catch (SdkException e) {
            // Print AWS errors here, while the SDK's classes can still load.
            // Under exec:java, an uncaught one is reported as a missing class instead.
            System.err.println("Bedrock call failed: " + e.getMessage());
        }
    }

    private static void print(ChatReply reply) {
        System.out.println(reply.text());
        System.out.printf("[stop=%s, input=%d tokens, output=%d tokens, %d ms]%n%n",
                reply.stopReason(), reply.inputTokens(), reply.outputTokens(), reply.latencyMs());
        if (reply.wasCutOff()) {
            System.out.println("Warning: the reply hit maxTokens and is incomplete.");
        }
    }
}
