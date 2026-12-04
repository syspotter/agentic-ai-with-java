package com.example.agents;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * The agent loop in its simplest form: the model decides, the program acts,
 * the result goes back to the model, and this repeats until it answers.
 * The model here is any implementation of {@link Model}; lesson 3 plugs in Bedrock.
 */
public final class AgentLoop {

    public sealed interface Step permits UseTool, Answer {}

    public record UseTool(String tool, String input) implements Step {}

    public record Answer(String text) implements Step {}

    @FunctionalInterface
    public interface Model {
        Step decide(String goal, List<String> observations);
    }

    private final Model model;
    private final Map<String, Function<String, String>> tools;
    private final int maxSteps;

    public AgentLoop(Model model, Map<String, Function<String, String>> tools, int maxSteps) {
        this.model = model;
        this.tools = Map.copyOf(tools);
        this.maxSteps = maxSteps;
    }

    public String run(String goal) {
        List<String> observations = new ArrayList<>();
        for (int step = 1; step <= maxSteps; step++) {
            switch (model.decide(goal, List.copyOf(observations))) {
                case Answer(String text) -> {
                    return text;
                }
                case UseTool(String tool, String input) -> {
                    Function<String, String> action = tools.get(tool);
                    String result = action == null
                            ? "Error: unknown tool '" + tool + "'"
                            : action.apply(input);
                    observations.add(tool + "(" + input + ") -> " + result);
                }
            }
        }
        throw new IllegalStateException("No answer after " + maxSteps + " steps");
    }
}
