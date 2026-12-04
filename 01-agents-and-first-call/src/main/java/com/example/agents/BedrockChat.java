package com.example.agents;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.ContentBlock;
import software.amazon.awssdk.services.bedrockruntime.model.ConversationRole;
import software.amazon.awssdk.services.bedrockruntime.model.ConverseResponse;
import software.amazon.awssdk.services.bedrockruntime.model.Message;
import software.amazon.awssdk.services.bedrockruntime.model.SystemContentBlock;

/** Sends a conversation to a model on Amazon Bedrock with the Converse API. */
public final class BedrockChat implements AutoCloseable {

    private final BedrockRuntimeClient client;
    private final String modelId;
    private final int maxTokens;

    public BedrockChat(Region region, String modelId, int maxTokens) {
        // Credentials come from the default chain: an AWS profile, environment
        // variables, or a Bedrock API key in AWS_BEARER_TOKEN_BEDROCK.
        this.client = BedrockRuntimeClient.builder()
                .region(region)
                .build();
        this.modelId = modelId;
        this.maxTokens = maxTokens;
    }

    public ChatReply send(String systemPrompt, Conversation conversation) {
        if (!conversation.readyToSend()) {
            throw new IllegalStateException("A conversation must end with a user turn");
        }
        List<Message> messages = conversation.turns().stream()
                .map(BedrockChat::toMessage)
                .toList();

        ConverseResponse response = client.converse(request -> request
                .modelId(modelId)
                .system(SystemContentBlock.fromText(systemPrompt))
                .messages(messages)
                .inferenceConfig(config -> config.maxTokens(maxTokens)));

        // A reply can hold several blocks, and newer models may start with
        // reasoning blocks. Keep only the text blocks, never just the first block.
        String text = response.output().message().content().stream()
                .map(ContentBlock::text)
                .filter(Objects::nonNull)
                .collect(Collectors.joining());

        return new ChatReply(
                text,
                response.stopReasonAsString(),
                response.usage().inputTokens(),
                response.usage().outputTokens(),
                response.metrics().latencyMs());
    }

    private static Message toMessage(Conversation.Turn turn) {
        ConversationRole role = turn.role() == Conversation.Role.USER
                ? ConversationRole.USER
                : ConversationRole.ASSISTANT;
        return Message.builder()
                .role(role)
                .content(ContentBlock.fromText(turn.text()))
                .build();
    }

    @Override
    public void close() {
        client.close();
    }
}
