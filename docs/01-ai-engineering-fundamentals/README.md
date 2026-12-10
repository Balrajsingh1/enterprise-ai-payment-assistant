# Chapter 01: AI Engineering Fundamentals

## 1. Introduction to Artificial Intelligence

Artificial Intelligence (AI) is a field of computer science focused on building systems capable of performing tasks that typically require human intelligence.

Examples include:

- Natural Language Processing
- Speech Recognition
- Image Recognition
- Decision Making
- Pattern Recognition
- Problem Solving
- Content Generation

AI systems can analyze information, identify patterns, make predictions and generate responses.

## 2. Traditional Programming vs AI Programming

### Traditional Programming

Traditional programming follows explicitly defined instructions written by developers.

The developer defines business rules, conditions and algorithms, and the computer executes them.

Example:

```java
public String getPaymentStatus(Payment payment) {

    if ("SUCCESS".equals(payment.getStatus())) {
        return "Payment completed successfully";
    }

    if ("FAILED".equals(payment.getStatus())) {
        return "Payment failed";
    }

    return "Payment is processing";
}
```

Characteristics:

- Explicit business rules.
- Deterministic execution.
- Predictable outputs for identical inputs and state.
- Developer-controlled algorithms.
- Suitable for financial transactions, validations and business operations.

### AI-Based Programming

AI-based programming uses trained models to understand input, recognize patterns and generate predictions or content.

Example:

A user asks:

"Why is my international payment pending?"

An AI-powered application can interpret the question and generate a natural-language explanation using relevant payment information.

Characteristics:

- Model-based processing.
- Probabilistic generation.
- Natural-language understanding.
- Ability to handle varied user queries.
- Useful for intelligent assistants, document analysis and summarization.

### Key Differences

| Traditional Programming | AI Programming |
|---|---|
| Explicit rules | Learned model behaviour |
| Developer writes logic | Model generates output |
| Deterministic execution | Probabilistic generation |
| Structured conditions | Natural-language instructions |
| Predictable outputs | Outputs can vary |
| Business-rule execution | Interpretation and generation |

**Important Engineering Principle:** AI complements traditional programming. Critical operations such as payment execution, authorization, transaction validation and database updates should remain under deterministic application control.

---

## 3. Relationship Between AI, ML, DL and Generative AI

These concepts are related and form a hierarchy.

### 3.1 Artificial Intelligence (AI)

AI is the broad field of creating intelligent systems capable of performing tasks associated with human intelligence.

### 3.2 Machine Learning (ML)

Machine Learning is a subset of AI.

It enables systems to learn patterns from historical data instead of requiring developers to explicitly define every possible rule.

Example: A banking fraud detection system learns from historical genuine and fraudulent transactions to predict whether a new transaction is suspicious.

Two important concepts:

- Training: Learning patterns from historical data.
- Inference: Applying the trained model to new data.

### 3.3 Deep Learning (DL)

Deep Learning is a subset of Machine Learning that uses neural networks containing multiple processing layers.

It is commonly used in:

- Image recognition.
- Speech recognition.
- Natural Language Processing.
- Complex pattern recognition.
- Large Language Models.

### 3.4 Generative AI

Generative AI focuses on generating new content based on learned patterns.

It can generate:

- Text
- Images
- Audio
- Video
- Computer code
- Structured information

Examples include conversational assistants, code-generation tools and document summarization applications.

### Conceptual Hierarchy

```text
Artificial Intelligence (AI)
          |
          v
    Machine Learning
          |
          v
     Deep Learning
          |
          v
  Generative AI Models
          |
          v
Large Language Models
```

Note: This is a simplified learning hierarchy. Not every Generative AI system is a Large Language Model, and not every Deep Learning model is generative.

---

## 4. Large Language Models (LLMs)

### 4.1 What is an LLM?

An LLM (Large Language Model) is a neural network trained on large amounts of language data to understand and generate human-readable text.

LLMs can perform tasks such as:

- Answering questions.
- Summarizing documents.
- Generating code.
- Explaining technical concepts.
- Translating languages.
- Extracting structured information.
- Conversational interactions.

Examples:

- GPT
- Claude
- Gemini
- Llama

An LLM acts as a language-processing and generation engine that applications can communicate with through APIs or local model integrations.

### 4.2 How Does an LLM Work?

Modern LLMs commonly use Transformer-based neural network architectures.

The simplified processing pipeline is:

```text
       User Input
            |
            v
       Tokenization
            |
            v
         Tokens
            |
            v
        Embeddings
            |
            v
    Transformer Layers
            |
            v
    Attention Mechanism
            |
            v
  Next-Token Probability
            |
            v
    Token Selection
            |
            v
   Response Generation
            |
            v
      Final Output
```

### 4.3 Tokenization

Tokenization is the process of converting input text into smaller units called tokens.

Example:

```text
Input:
Explain why payment is pending.
```

Illustrative token representation:

```text
["Explain", " why", " payment", " is", " pending", "."]
```

A token can represent:

- A complete word.
- A part of a word.
- Punctuation.
- A whitespace-prefixed word fragment.

Tokenization depends on the tokenizer used by the model.

**Important:** One token is not necessarily equal to one word or one character.

### 4.4 Embeddings

Embeddings are numerical vector representations of tokens or other data.

Neural networks process numerical representations rather than raw text.

Illustrative example:

```text
payment -> [0.21, 0.84, -0.32, 0.19]
transfer -> [0.18, 0.79, -0.28, 0.25]
```

These values are illustrative, not actual model embeddings.

Embeddings help represent semantic and contextual information in a mathematical form.

Common applications:

- Semantic search.
- Document similarity.
- Recommendation systems.
- Retrieval-Augmented Generation (RAG).

### 4.5 Transformer Architecture

The Transformer is a neural network architecture introduced for processing sequential data, especially language.

It is a foundation of many modern LLMs.

Important components include:

- Token embeddings.
- Positional information.
- Attention layers.
- Feed-forward neural networks.
- Normalization layers.

Transformer models use attention mechanisms to process relationships between different tokens.

### 4.6 Attention Mechanism

Attention helps a model determine which parts of the input are relevant when processing a particular token.

Example:

"The payment was rejected because the beneficiary account was invalid."

The model needs to understand relationships between:

- Payment.
- Rejected.
- Beneficiary account.
- Invalid.

Attention enables contextual processing rather than treating every token independently.

### 4.7 Next-Token Prediction

Autoregressive LLMs generate text by repeatedly predicting the next token based on the preceding context.

Example:

```text
Input:
The payment status is
```

Illustrative possible next-token probabilities:

| Candidate | Probability |
|---|---:|
| Pending | 45% |
| Successful | 30% |
| Failed | 20% |
| Other | 5% |

The model selects a token and repeats the process until the response is complete or a stopping condition is reached.

This is the fundamental mechanism behind autoregressive text generation.

---

## 5. Model Training vs Inference vs Fine-Tuning

These are three important concepts in AI engineering.

### Training

Training is the process of learning model parameters from large datasets.

During training, the model adjusts its internal parameters to improve its predictions.

### Inference

Inference means using an already-trained model to generate predictions or responses.

When a Spring Boot application sends a prompt to an LLM provider, it normally performs inference.

### Fine-Tuning

Fine-tuning involves additional training of an existing model using a more specific dataset to adapt its behaviour to a particular task or domain.

### Comparison

| Training | Fine-Tuning | Inference |
|---|---|---|
| Initial model learning | Additional model adaptation | Model execution |
| Large training datasets | Task-specific datasets | User prompts and context |
| Updates model parameters | Updates model parameters | Uses existing parameters |
| Computationally intensive | Requires training resources | Performed during application requests |

**Important:** Sending a prompt to an LLM does not train or fine-tune the model.

---

## 6. Tokens and Context Windows

### 6.1 What is a Token?

A token is the basic unit of text processed by a language model.

The total token count depends on:

- Input text.
- Tokenizer.
- Language.
- Formatting.
- Special tokens and message structure.

### 6.2 What is a Context Window?

A context window defines the maximum amount of information a model can process during a particular interaction.

It can include:

1. System instructions.
2. User messages.
3. Previous conversation history.
4. Retrieved documents.
5. Application-provided context.
6. Generated response allowance.

### 6.3 Context Window Example

Suppose a model request uses:

| Content | Tokens |
|---|---:|
| System instructions | 500 |
| Conversation history | 1,500 |
| Retrieved documents | 5,000 |
| User question | 100 |
| Reserved output | 1,000 |
| **Total** | **8,100** |

If the applicable context limit is 8,000 tokens, this request cannot fit as planned.

### 6.4 Why Context Management Matters

Poor context management can cause:

- Context-window overflow.
- Increased API cost.
- Higher response latency.
- Irrelevant information being included.
- Reduced answer quality.

Enterprise AI applications need strategies for:

- Conversation management.
- Token budgeting.
- Document chunking.
- Context selection.
- Retrieval optimization.

---

## 7. Prompt Engineering

### 7.1 What is a Prompt?

A prompt is the instruction and information provided to an LLM to guide its response.

Prompt engineering is the process of designing effective prompts to obtain relevant, accurate and appropriately formatted outputs.

### 7.2 Main Components of a Prompt

**System Instructions**

Define the model's role, behaviour and constraints.

**User Message**

Contains the actual user request.

**Context**

Provides relevant information needed to answer the request.

**Output Instructions**

Define the expected response format, style and structure.

### 7.3 Weak vs Improved Prompt

Weak prompt:

```text
Explain payment.
```

Improved prompt:

```text
You are an enterprise banking payment assistant.

Explain the meaning of a pending international payment.

Use simple language.
Do not assume that the payment has succeeded.
Explain what confirmation may still be required.
```

The improved prompt gives the model a clear role, task and constraints.

### 7.4 Important Prompt Engineering Principles

- Provide clear instructions.
- Specify the model's role.
- Supply relevant context.
- Avoid ambiguous requirements.
- Define the expected output.
- Include appropriate constraints.
- Validate generated responses.

**Security Consideration:** Prompts are not security boundaries. Authentication, authorization, validation and business rules must be enforced by the application itself.

---

## 8. Introduction to Spring AI

### 8.1 What is Spring AI?

Spring AI is a Spring ecosystem framework that simplifies the development of AI-powered applications.

It provides abstractions and integrations for connecting Java and Spring Boot applications with AI models and related infrastructure.

It supports capabilities such as:

- Chat model integration.
- Prompt management.
- Embedding models.
- Vector databases.
- Conversation memory.
- Tool/function calling.
- Retrieval-Augmented Generation.
- AI application workflows.

### 8.2 Why Spring AI?

Without an abstraction framework, developers may need to implement provider-specific integration logic for:

- HTTP communication.
- Authentication.
- Request serialization.
- Response parsing.
- Error handling.
- Streaming.
- Tool interactions.

Spring AI simplifies these integrations by providing common application-facing abstractions.

### 8.3 Spring Boot vs Spring AI

| Spring Boot | Spring AI |
|---|---|
| Application development framework | AI application development framework |
| REST API development | Chat model integration |
| Dependency injection | AI component integration |
| Database integration | Vector store integration |
| Application configuration | AI provider configuration |
| Auto-configuration | AI component auto-configuration |

### 8.4 Java Ecosystem Analogy

Spring Data provides abstractions for interacting with databases.

Similarly, Spring AI provides abstractions for interacting with AI models and related components.

The abstraction reduces provider-specific implementation complexity.

However, different providers may support different capabilities, and provider-specific configuration may still be required.

---

## 9. Core Spring AI Components

### ChatClient

A high-level fluent API for interacting with chat models.

It simplifies prompt construction, model interaction and response retrieval.

### ChatModel

An abstraction representing an integration with a chat model.

It handles model-specific communication through the configured provider implementation.

### Prompt

Represents the input provided to a model, including messages and instructions.

### Advisors

Reusable components that can intercept and enhance AI request/response processing.

They can support concerns such as conversation memory and retrieval workflows.

### EmbeddingModel

Converts text or other supported input into numerical vector representations.

### VectorStore

Stores and retrieves embeddings for similarity-based retrieval.

### ChatMemory

Maintains conversation context across interactions.

### Tools

Expose application-defined functions to a model so it can request specific operations through controlled application integrations.

---

## 10. Enterprise AI Engineering Principles

When integrating AI into enterprise banking applications, the following principles are essential.

### 10.1 Source of Truth

The LLM should not be treated as the authoritative source for real-time payment information.

Payment databases and authorized banking services remain authoritative.

### 10.2 Deterministic Business Logic

Critical operations must remain under application control.

Examples:

- Payment execution.
- Account validation.
- Transaction authorization.
- Balance checks.
- Database updates.

### 10.3 Hallucination

Hallucination refers to generated information that is incorrect, fabricated or unsupported by the available evidence.

This is particularly important in banking applications because incorrect explanations can mislead customers and employees.

### 10.4 Data Security

Enterprise AI applications must consider:

- Authentication.
- Authorization.
- Data privacy.
- Sensitive information handling.
- Prompt injection.
- Audit logging.
- Secure model integration.

### 10.5 Human Oversight

High-impact financial operations should have appropriate approval workflows and controls rather than relying on generated model decisions.

---

## 11. Chapter Summary

Day 1 established the conceptual foundation of AI engineering.

Key concepts:

1. AI is the broader field of building intelligent systems.
2. Machine Learning enables systems to learn patterns from data.
3. Deep Learning uses multi-layer neural networks.
4. Generative AI creates new content.
5. LLMs understand and generate language.
6. Tokenization converts text into tokens.
7. Embeddings represent information numerically.
8. Transformers use attention to process contextual relationships.
9. Autoregressive LLMs generate responses through next-token prediction.
10. Training and inference are different processes.
11. Context windows define model input/output capacity.
12. Prompt engineering guides model behaviour.
13. Spring AI simplifies AI integration in Java applications.
14. ChatClient and ChatModel are important Spring AI abstractions.
15. Enterprise AI systems must enforce business rules and security independently of the LLM.

---

## 12. Important Technical Terminology

| Term | Meaning |
|---|---|
| AI | Artificial Intelligence |
| ML | Machine Learning |
| DL | Deep Learning |
| GenAI | Generative Artificial Intelligence |
| LLM | Large Language Model |
| NLP | Natural Language Processing |
| Token | Basic unit of text processed by a model |
| Tokenization | Conversion of text into tokens |
| Embedding | Numerical vector representation |
| Transformer | Neural network architecture |
| Attention | Mechanism for contextual information processing |
| Inference | Running a trained model |
| Fine-tuning | Additional training of an existing model |
| Context Window | Model's available context capacity |
| Prompt | Instructions and information supplied to a model |
| Hallucination | Incorrect or unsupported generated information |
| RAG | Retrieval-Augmented Generation |
| LLM Provider | Service or platform exposing an AI model |

---

**Chapter:** 01 – AI Engineering Fundamentals  
**Category:** Theoretical Foundations  
**Learning Objective:** Understand the fundamental concepts required to build enterprise-grade Generative AI applications using Java and Spring AI.