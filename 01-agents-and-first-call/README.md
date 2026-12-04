# 01 · What Is an AI Agent? LLM Basics for Java Developers

Code for lesson 1 of *Master Agentic AI with Java: Spring AI & AWS Bedrock*.

## Requirements

- Java 25, Maven 3.9+
- An AWS account with Amazon Bedrock. For Anthropic models, submit the one-time
  First Time Use form (open a Claude model in the Bedrock console playground).

## Configure

```bash
export AWS_REGION=us-east-1
export AWS_BEARER_TOKEN_BEDROCK=<your-api-key>   # or use an AWS CLI profile
# optional: export BEDROCK_MODEL_ID=global.anthropic.claude-haiku-5-5
```

## Run

```bash
mvn test                 # offline tests, no AWS account needed
RUN_LIVE=1 mvn test      # also calls Bedrock (costs a fraction of a cent)
mvn -q compile exec:java # runs FirstCall
```

## Files

| File | What it shows |
|---|---|
| `BedrockChat` | A Converse API call: system prompt, history, maxTokens, text blocks, usage |
| `Conversation` | The history you resend on every call, because the model is stateless |
| `ChatReply` | The reply as a plain record: text, stop reason, tokens, latency, cost |
| `AgentLoop` | The think → act → observe loop with a step limit, no AI library |
| `FirstCall` | Two calls, showing the input tokens grow with the history |

Pinned versions: AWS SDK BOM 2.59.13, JUnit 6.0.3, Surefire 3.5.5, exec-maven-plugin 3.7.0.
