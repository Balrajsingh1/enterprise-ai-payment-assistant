
package com.enterprise.paymentassistant.ai;

public class PromptBudget {

    // Maximum context capacity (illustrative model limit)
    private static final int CONTEXT_WINDOW = 32000;

    // Reserve tokens for the LLM-generated response
    private static final int RESERVED_OUTPUT_TOKENS = 4000;

    /**
     * Estimates token count.
     *
     * This is an educational approximation.
     * Actual tokenization depends on the LLM model.
     */
    public static int estimateTokens(String text) {

        if (text == null || text.isBlank()) {
            return 0;
        }

        return (int) Math.ceil(text.length() / 4.0);
    }

    /**
     * Calculates total estimated input tokens.
     */
    public static int calculateInputTokens(
            String systemPrompt,
            String userQuestion,
            String conversationHistory,
            String paymentContext) {

        return estimateTokens(systemPrompt)
                + estimateTokens(userQuestion)
                + estimateTokens(conversationHistory)
                + estimateTokens(paymentContext);
    }

    /**
     * Calculates remaining context capacity
     * after reserving output tokens.
     */
    public static int calculateRemainingTokens(
            String systemPrompt,
            String userQuestion,
            String conversationHistory,
            String paymentContext) {

        int inputTokens = calculateInputTokens(
                systemPrompt,
                userQuestion,
                conversationHistory,
                paymentContext
        );

        return CONTEXT_WINDOW
                - inputTokens
                - RESERVED_OUTPUT_TOKENS;
    }

    /**
     * Checks whether the request fits
     * within the available token budget.
     */
    public static boolean canProcess(
            String systemPrompt,
            String userQuestion,
            String conversationHistory,
            String paymentContext) {

        return calculateRemainingTokens(
                systemPrompt,
                userQuestion,
                conversationHistory,
                paymentContext
        ) >= 0;
    }

    /**
     * Main method for testing our utility.
     */
    public static void main(String[] args) {

        String systemPrompt =
                "You are an Enterprise AI Payment Assistant.";

        String userQuestion =
                "Why did my SEPA payment fail?";

        String conversationHistory =
                "Customer previously asked about payment status.";

        String paymentContext =
                "Transaction TXN123 has status FAILED "
                + "and reason code TIMEOUT.";

        int inputTokens = calculateInputTokens(
                systemPrompt,
                userQuestion,
                conversationHistory,
                paymentContext
        );

        int remainingTokens = calculateRemainingTokens(
                systemPrompt,
                userQuestion,
                conversationHistory,
                paymentContext
        );

        boolean canProcess = canProcess(
                systemPrompt,
                userQuestion,
                conversationHistory,
                paymentContext
        );

        System.out.println("===== PROMPT BUDGET REPORT =====");

        System.out.println("Context Window: " + CONTEXT_WINDOW);

        System.out.println("System Prompt Tokens: "
                + estimateTokens(systemPrompt));

        System.out.println("User Question Tokens: "
                + estimateTokens(userQuestion));

        System.out.println("Conversation History Tokens: "
                + estimateTokens(conversationHistory));

        System.out.println("Payment Context Tokens: "
                + estimateTokens(paymentContext));

        System.out.println("Total Input Tokens: " + inputTokens);

        System.out.println("Reserved Output Tokens: "
                + RESERVED_OUTPUT_TOKENS);

        System.out.println("Remaining Tokens: " + remainingTokens);

        System.out.println("Can Process Request: " + canProcess);

        System.out.println("================================");
    }
}
