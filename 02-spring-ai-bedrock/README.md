# 02 · Spring AI on Amazon Bedrock: ChatClient, Prompts and Structured Output

Code for lesson 2 of *Master Agentic AI with Java: Spring AI & AWS Bedrock*.

A Spring Boot app that answers customer questions and triages support tickets into a
Java record, with schema validation, business rules, retries and a fallback to a person.

## Run

```bash
cd 02-spring-ai-bedrock
set -a; source ../.env; set +a
mvn test                    # offline tests, no AWS account needed
RUN_LIVE=1 mvn test         # also calls Bedrock
mvn -q spring-boot:run      # runs the demo in SupportApplication
```

Defaults: `ap-south-1` and `apac.amazon.nova-micro-v1:0`, overridable with `AWS_REGION`
and `BEDROCK_MODEL_ID`. Claude 5.x models reject the temperature Spring AI sends by
default, so use a model that accepts it, such as Amazon Nova.

## Files

| File | What it shows |
|---|---|
| `SupportAnswers` | `ChatClient` with a system prompt; plain text and token usage |
| `ChatClientTriageModel` | A prompt template, and `.entity()` into a record with `validateSchema()` |
| `TicketTriage` | The record and enums the model must fill |
| `TriageRules` | Business checks a schema cannot do, such as invented order ids |
| `TriageService` | Validate, retry with the problems, then fall back to a person |

Pinned versions: Spring Boot 4.2.0, Spring AI 2.1.0 (JUnit comes from Spring Boot).
