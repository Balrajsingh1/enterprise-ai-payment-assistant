
package com.enterprise.paymentassistant.ai.embedding;

public final class VectorMath {

    private VectorMath() {
        // Utility class
    }

    private static void validate(
            double[] a,
            double[] b) {

        if (a == null || b == null) {
            throw new IllegalArgumentException(
                    "Vectors cannot be null");
        }

        if (a.length == 0 || b.length == 0) {
            throw new IllegalArgumentException(
                    "Vectors cannot be empty");
        }

        if (a.length != b.length) {
            throw new IllegalArgumentException(
                    "Vector dimensions must match");
        }

        for (double value : a) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Vector contains invalid values");
            }
        }

        for (double value : b) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Vector contains invalid values");
            }
        }
    }

    public static double magnitude(double[] vector) {

        if (vector == null || vector.length == 0) {
            throw new IllegalArgumentException(
                    "Vector cannot be null or empty");
        }

        double sum = 0.0;

        for (double value : vector) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Invalid vector value");
            }

            sum += value * value;
        }

        return Math.sqrt(sum);
    }

    public static double dotProduct(
            double[] a,
            double[] b) {

        validate(a, b);

        double result = 0.0;

        for (int i = 0; i < a.length; i++) {
            result += a[i] * b[i];
        }

        return result;
    }

    public static double cosineSimilarity(
            double[] a,
            double[] b) {

        validate(a, b);

        double magnitudeA = magnitude(a);
        double magnitudeB = magnitude(b);

        if (magnitudeA == 0 || magnitudeB == 0) {
            throw new IllegalArgumentException(
                    "Cosine similarity undefined for zero vectors");
        }

        return dotProduct(a, b)
                / (magnitudeA * magnitudeB);
    }

    public static double euclideanDistance(
            double[] a,
            double[] b) {

        validate(a, b);

        double sum = 0.0;

        for (int i = 0; i < a.length; i++) {

            double difference = a[i] - b[i];

            sum += difference * difference;
        }

        return Math.sqrt(sum);
    }

    public static double[] normalize(double[] vector) {

        if (vector == null || vector.length == 0) {
            throw new IllegalArgumentException(
                    "Vector cannot be null or empty");
        }

        double magnitude = magnitude(vector);

        if (magnitude == 0) {
            throw new IllegalArgumentException(
                    "Cannot normalize a zero vector");
        }

        double[] normalized = new double[vector.length];

        for (int i = 0; i < vector.length; i++) {
            normalized[i] = vector[i] / magnitude;
        }

        return normalized;
    }
}
