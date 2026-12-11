## Day 2 – Understanding LLM Internals

### Learning Objectives

Understand how Large Language Models (LLMs) process input and generate responses, including tokenization, context windows, inference, temperature and hallucinations.

### 1. What is an LLM?

A Large Language Model (LLM) is an AI model trained on large amounts of text data to understand and generate human-like language.

LLMs generate responses by predicting the next token based on previously processed tokens and learned model parameters.

Unlike traditional Java applications, which execute explicitly programmed business logic, LLMs generate probabilistic outputs.

### 2. Tokens and Tokenization

A token is a unit of text processed by an LLM.

Tokens can represent:
- Complete words.
- Parts of words.
- Punctuation.
- Numbers and other text units.

Tokenization converts input text into tokens that the model can process.

**Why tokens matter:**
- API usage and pricing.
- Context window limitations.
- Request processing.
- Input and output token consumption.

Tokenization differs between models and their tokenizers.

### 3. Context Window

A context window represents the maximum token capacity a model can process for a request.

It includes relevant input such as:
- System instructions.
- User prompts.
- Conversation history.
- Retrieved documents and other context.
- Generated output, subject to provider-specific limits.

Context management is important for controlling token usage, latency and API costs.

### 4. LLM Inference

Inference is the process of using a trained model to generate predictions for new input.

Simplified inference workflow:

1. Receive input text.
2. Tokenize the input.
3. Convert tokens into numerical representations.
4. Process the input through the neural network.
5. Calculate next-token probabilities.
6. Select the next token.
7. Repeat until response generation finishes.

**Training vs Inference**

- Training: Learns model parameters from training data.
- Inference: Uses learned parameters to generate responses.

Our Enterprise AI Payment Assistant will primarily use inference rather than training a foundation model.

### 5. Temperature

Temperature controls the randomness of token selection during response generation.

Typical interpretation:

- Low temperature: More predictable and consistent responses.
- Moderate temperature: More variation.
- High temperature: More unpredictable responses.

Temperature does not guarantee factual correctness.

For enterprise payment explanations, conservative generation settings are generally preferable.

### 6. Hallucinations

Hallucination occurs when an LLM generates information that sounds convincing but is incorrect, unsupported or fabricated.

Common reasons:
- Missing context.
- Ambiguous instructions.
- Incorrect assumptions.
- Lack of access to trusted enterprise information.

**Enterprise prevention strategies:**

1. Retrieve authoritative information from backend services.
2. Provide relevant context to the LLM.
3. Use clear system instructions.
4. Validate generated responses.
5. Keep critical business decisions in deterministic Java services.

Important principle:

**LLM explains payment status; Java business logic determines payment status.**

### 7. LLM Request Processing Architecture

A simplified request flow:

User Request → Spring Boot API → Prompt Builder → Tokenization → Context Processing → LLM Inference → Generated Response → Java Validation → API Response.

The model provider generally handles tokenization and inference internally.

### 8. Practical Implementation – Prompt Budget Utility

**Package:**

`com.enterprise.paymentassistant.ai`

**Class:**

`PromptBudget.java`

Implemented an educational Java utility to understand token estimation and context window management.

The utility contains:

| Method | Responsibility |
|---|---|
| `estimateTokens()` | Estimates token consumption from text |
| `calculateInputTokens()` | Calculates total estimated input tokens |
| `calculateRemainingTokens()` | Calculates remaining context capacity |
| `canProcess()` | Checks whether a request fits the available budget |
| `main()` | Demonstrates the implementation |

**Important:** The implementation uses an approximate four-characters-per-token heuristic for educational purposes. It is not an actual model tokenizer and should not be used for production token-limit enforcement.

### 9. Enterprise AI Payment Assistant Applications

Today's concepts will help us implement:

- Token usage management.
- Context window management.
- Conversation history handling.
- Payment documentation retrieval.
- Reliable AI-generated payment explanations.
- Hallucination prevention.

### Key Takeaways

1. LLMs generate responses through next-token prediction.
2. Tokens are the basic processing units of language models.
3. Context windows limit the information available to the model.
4. Inference uses an already trained model.
5. Temperature influences response variability.
6. Hallucinations are an important enterprise AI risk.
7. Business-critical decisions must remain under deterministic application control.

**Day 2 Status: Completed – LLM Fundamentals and Prompt Budget Implementation.**