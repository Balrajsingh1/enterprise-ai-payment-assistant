
package com.enterprise.paymentassistant.ai.provider;

import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;

@RestController
@RequestMapping("/api/ai/providers")
public class ModelProviderController {

    private final ChatProvider chatProvider;
    private final EmbeddingProvider embeddingProvider;

    public ModelProviderController(ChatProvider chatProvider,
                                   EmbeddingProvider embeddingProvider) {
        this.chatProvider = chatProvider;
        this.embeddingProvider = embeddingProvider;
    }

    public record PromptRequest(String prompt) {}

    public record EmbeddingRequest(String text) {}

    public record SimilarityRequest(String text1, String text2) {}

    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody PromptRequest request) {

        String answer = chatProvider.chat(request.prompt());

        return Map.of("answer", answer);
    }

    @PostMapping("/embedding")
    public Map<String, Object> embedding(
            @RequestBody EmbeddingRequest request) {

        double[] vector = embeddingProvider.embed(request.text());

        return Map.of(
                "dimensions", vector.length,
                "preview", Arrays.copyOf(vector, Math.min(8, vector.length))
        );
    }

    @PostMapping("/similarity")
    public Map<String, Object> similarity(
            @RequestBody SimilarityRequest request) {

        double[] vector1 = embeddingProvider.embed(request.text1());
        double[] vector2 = embeddingProvider.embed(request.text2());

        double score = cosineSimilarity(vector1, vector2);

        return Map.of(
                "text1", request.text1(),
                "text2", request.text2(),
                "dimensions", vector1.length,
                "cosineSimilarity", score
        );
    }

    private double cosineSimilarity(double[] a, double[] b) {

        if (a.length != b.length) {
            throw new IllegalArgumentException(
                    "Embedding dimensions do not match");
        }

        double dotProduct = 0.0;
        double magnitudeA = 0.0;
        double magnitudeB = 0.0;

        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            magnitudeA += a[i] * a[i];
            magnitudeB += b[i] * b[i];
        }

        if (magnitudeA == 0.0 || magnitudeB == 0.0) {
            throw new IllegalArgumentException(
                    "Cannot compare a zero vector");
        }

        return dotProduct /
                (Math.sqrt(magnitudeA) * Math.sqrt(magnitudeB));
    }
}
