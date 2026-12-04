package com.example.support;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;

/** Free-text answers to customer questions, with a fixed system prompt. */
@Service
public class SupportAnswers {

    private final ChatClient chatClient;

    public SupportAnswers(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("""
                        You are a support assistant for an online shop that sells home office products.
                        Answer in at most three sentences, in plain text.
                        You do not know delivery times, stock or order details. If asked, say so
                        and offer to connect the customer with a person.
                        """)
                .build();
    }

    public String answer(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

    public AnswerWithUsage answerWithUsage(String question) {
        ChatResponse response = chatClient.prompt()
                .user(question)
                .call()
                .chatResponse();
        Usage usage = response.getMetadata().getUsage();
        return new AnswerWithUsage(
                response.getResult().getOutput().getText(),
                usage.getPromptTokens(),
                usage.getCompletionTokens());
    }

    public record AnswerWithUsage(String text, Integer inputTokens, Integer outputTokens) {}
}
