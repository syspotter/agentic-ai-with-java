package com.example.support;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SupportApplication {

    static final String SAMPLE_TICKET = """
            Hi, I ordered a desk lamp (order 10423) on 2 March and it still has not arrived.
            I was also charged twice for it. Please sort this out today, I need it for work.
            Asha""";

    @Bean
    TriageService triageService(TriageModel triageModel) {
        return new TriageService(triageModel, new TriageRules(), 2);
    }

    public static void main(String[] args) {
        try (var context = SpringApplication.run(SupportApplication.class, args)) {
            var answers = context.getBean(SupportAnswers.class);
            var reply = answers.answerWithUsage("Do you deliver to Pune, and how long does it take?");
            System.out.println(reply.text());
            System.out.printf("[input=%d tokens, output=%d tokens]%n%n", reply.inputTokens(), reply.outputTokens());

            var triageService = context.getBean(TriageService.class);
            TriageResult result = triageService.triage(SAMPLE_TICKET);
            System.out.println(result.triage());
            System.out.println("accepted=" + result.accepted() + ", attempts=" + result.attempts()
                    + ", problems=" + result.problems());
        }
    }
}
