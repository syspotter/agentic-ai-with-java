package com.example.agents;

/** What came back from one model call, without any AWS SDK types. */
public record ChatReply(String text, String stopReason, int inputTokens, int outputTokens, long latencyMs) {

    /** True when the model hit the maxTokens limit before it finished. */
    public boolean wasCutOff() {
        return "max_tokens".equals(stopReason);
    }

    public int totalTokens() {
        return inputTokens + outputTokens;
    }

    /** Prices are per million tokens, in US dollars, as on the Bedrock pricing page. */
    public double costInDollars(double inputPricePerMillion, double outputPricePerMillion) {
        return inputTokens * inputPricePerMillion / 1_000_000
                + outputTokens * outputPricePerMillion / 1_000_000;
    }
}
