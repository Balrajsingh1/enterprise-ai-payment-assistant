package com.enterprise.paymentassistant.dto;

public record AIChatResponse(
        String question,
        String answer,
        String provider,
        String model
) {
}