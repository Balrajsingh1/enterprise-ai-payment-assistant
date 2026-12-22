package com.enterprise.paymentassistant.service;

import com.enterprise.paymentassistant.dto.AIChatResponse;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AIChatService {
    private static final String PAYMENT_SYSTEM_PROMPT = """
        You are an enterprise banking and payment systems assistant.

        Your domain is ISO 20022 financial messaging,
        SWIFT payments, SEPA, and banking payment processing.

        Important rules:
        1. Interpret pacs, pain, camt and other ISO 20022
           message identifiers in the financial messaging context.
        2. Never interpret PACS as medical imaging.
        3. Provide technically accurate and concise answers.
        4. Explain message purpose, participating parties,
           and practical payment-flow usage.
        5. Do not invent ISO 20022 message definitions.
        6. If you are uncertain, explicitly say so.
        7. Do not expose internal reasoning.
        8. Distinguish standard definitions from scheme-specific
           implementation rules.
        """;


    private final ChatClient chatClient;
    private final String model;

    public AIChatService(
            ChatClient.Builder chatClientBuilder,
            @Value("${ai.providers.ollama.chat-model}") String model) {
        this.chatClient = chatClientBuilder.build();
        this.model = model;
    }

    public AIChatResponse ask(String message) {

       /* String answer = chatClient.prompt()
                .user(message)
                .call()
                .content();*/
        //ollama is halucinating so trying with system prompt
        String answer = chatClient.prompt()
                .system(PAYMENT_SYSTEM_PROMPT)
                .user(message)
                .call()
                .content();
        return new AIChatResponse(
                message,
                answer,
                "OLLAMA",
                model
        );
    }
}