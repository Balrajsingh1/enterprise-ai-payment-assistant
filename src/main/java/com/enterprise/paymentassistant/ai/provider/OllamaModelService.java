
package com.enterprise.paymentassistant.ai.provider;

import tools.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class OllamaModelService
        implements ChatProvider, EmbeddingProvider {

    private final RestClient restClient;
    private final String chatModel;
    private final String embeddingModel;

    public OllamaModelService(
            RestClient ollamaRestClient,
            @Value("${ai.providers.ollama.chat-model}") String chatModel,
            @Value("${ai.providers.ollama.embedding-model}") String embeddingModel) {

        this.restClient = ollamaRestClient;
        this.chatModel = chatModel;
        this.embeddingModel = embeddingModel;
    }

    public String chat(String prompt) {

        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Prompt cannot be empty");
        }

        Map<String, Object> request = Map.of(
                "model", chatModel,
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", prompt
                        )
                ),
                "stream", false
        );

        JsonNode response = restClient.post()
                .uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(JsonNode.class);

        if (response == null ||
                !response.hasNonNull("message") ||
                !response.path("message").hasNonNull("content")) {
            throw new IllegalStateException(
                    "Invalid chat response received from Ollama");
        }

        return response.path("message")
                .path("content")
                .asText();
    }

    public double[] embed(String input) {

        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Input cannot be empty");
        }

        Map<String, Object> request = Map.of(
                "model", embeddingModel,
                "input", input
        );

        JsonNode response = restClient.post()
                .uri("/api/embed")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(JsonNode.class);

        JsonNode vector = response == null
                ? null
                : response.path("embeddings").path(0);

        if (vector == null || !vector.isArray() || vector.isEmpty()) {
            throw new IllegalStateException(
                    "Invalid embedding response received from Ollama");
        }

        double[] result = new double[vector.size()];

        for (int i = 0; i < vector.size(); i++) {
            result[i] = vector.get(i).asDouble();
        }

        return result;
    }
}
