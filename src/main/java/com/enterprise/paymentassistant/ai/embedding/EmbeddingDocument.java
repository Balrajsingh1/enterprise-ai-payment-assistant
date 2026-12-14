package com.enterprise.paymentassistant.ai.embedding;

import java.util.Map;
import java.util.Objects;

public record EmbeddingDocument(
        String id,
        String content,
        double[] embedding,
        Map<String, String> metadata) {

    public EmbeddingDocument {

        Objects.requireNonNull(id, "id is required");
        Objects.requireNonNull(content, "content is required");
        Objects.requireNonNull(embedding, "embedding is required");
        Objects.requireNonNull(metadata, "metadata is required");

        if (embedding.length == 0) {
            throw new IllegalArgumentException(
                    "Embedding cannot be empty");
        }

        embedding = embedding.clone();
        metadata = Map.copyOf(metadata);
    }

    @Override
    public double[] embedding() {
        return embedding.clone();
    }
}