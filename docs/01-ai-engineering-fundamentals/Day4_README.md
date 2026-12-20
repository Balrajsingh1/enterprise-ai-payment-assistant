# Day 4 – LLM and Embedding Model Providers

## 1. Learning Objectives

Understand how AI model providers work and how an application communicates with different LLM and embedding models.

By the end of this chapter, we should understand:

- The difference between an AI provider and an AI model.
- The difference between chat models and embedding models.
- How applications communicate with models through HTTP APIs.
- Hosted AI models vs locally running models.
- How to build provider-independent Java interfaces.
- How to integrate Ollama with a Spring Boot application.
- How to prepare an architecture that supports multiple AI providers.

---

## 2. AI Provider vs AI Model

An **AI provider** is the platform or service that makes AI models available to applications.

An **AI model** is the actual trained model that performs a task.

Examples:

| Provider | Example model |
|---|---|
| OpenAI | GPT models |
| Anthropic | Claude models |
| Google | Gemini models |
| Ollama | Locally hosted models |
| AWS Bedrock | Models available through Bedrock |

A provider can expose multiple models, and each model can have different capabilities, performance, cost, and limitations.

### Chat Model vs Embedding Model

**Chat model**

- Accepts prompts or conversation messages.
- Generates natural-language responses.
- Used for explanations, summaries, and conversational interactions.

**Embedding model**

- Accepts text as input.
- Converts text into a numerical vector.
- Represents semantic information in a mathematical form.
- Used for semantic search and retrieval.

Important distinction:

An embedding model generates vectors. Our `VectorMath` utility calculates mathematical similarity between vectors, while `SemanticSearchService` ranks documents based on similarity.

---

## 3. How an Application Communicates with an AI Provider

A typical request flow:

1. The Java application prepares a request.
2. The application sends an HTTP request to the provider.
3. The provider processes the request using the configured model.
4. The provider returns a response.
5. The application parses and uses the response.

Conceptually:

```text
Spring Boot Application
        |
        | HTTP Request
        v
    AI Provider
        |
        v
   Configured Model
        |
        v
  Model Inference
        |
        v
   HTTP Response
        |
        v
Spring Boot Application
```

The provider handles model execution. Our application is responsible for request construction, response handling, validation, error handling, and business integration.

---

## 4. Hosted Models vs Local Models

### Hosted Models

Models run on infrastructure managed by an external provider.

Examples include OpenAI, Anthropic, and Google AI services.

Advantages:
- No need to manage model-serving infrastructure.
- Easier access to powerful models.
- Provider manages model deployment and scaling.

Considerations:
- API usage costs.
- Network dependency.
- Rate limits and provider availability.
- Data privacy and compliance requirements.

### Local Models

Models run on infrastructure controlled by us.

For learning, we selected **Ollama** to run models locally.

Advantages:
- Useful for development and experimentation.
- No external hosted-model API key required for local inference.
- Greater control over the local model runtime.

Considerations:
- Hardware and memory requirements.
- Model performance depends on available resources.
- We are responsible for managing the local runtime.

---

## 5. Ollama Setup

Install Ollama on macOS:

```bash
brew install ollama
```

Start the Ollama server:

```bash
ollama serve
```

Check the API:

```bash
curl http://localhost:11434/api/version
```

Download a chat model:

```bash
ollama pull qwen3:4b
```

Download an embedding model:

```bash
ollama pull nomic-embed-text
```

List installed models:

```bash
ollama list
```

### Test Chat Model

```bash
curl http://localhost:11434/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "qwen3:4b",
    "messages": [
      {
        "role": "user",
        "content": "Explain AC04 in ISO 20022 payment processing in simple terms."
      }
    ],
    "stream": false
  }'
```

### Test Embedding Model

```bash
curl http://localhost:11434/api/embed \
  -H "Content-Type: application/json" \
  -d '{
    "model": "nomic-embed-text",
    "input": [
      "AC04 means account closed.",
      "RJCT indicates that a payment has been rejected."
    ]
  }'
```

The embedding response contains numerical vectors. Their dimensionality depends on the selected embedding model and its configuration.

---

## 6. Spring Boot Integration

We use Spring's `RestClient` to communicate with the Ollama HTTP API.

### Application Configuration

Add the following configuration to `application.yml`, preserving existing application settings:

```yaml
ai:
  providers:
    ollama:
      base-url: http://localhost:11434
      chat-model: qwen3:4b
      embedding-model: nomic-embed-text
```

### Package Structure

```text
com.enterprise.paymentassistant
|
+-- ai
|   |
|   +-- provider
|   |   +-- OllamaClientConfig.java
|   |   +-- OllamaModelService.java
|   |   +-- ChatProvider.java
|   |   +-- EmbeddingProvider.java
|   |
|   +-- embedding
|       +-- VectorMath.java
|       +-- EmbeddingDocument.java
|       +-- SemanticSearchService.java
|
+-- controller
    +-- ModelProviderController.java
```

### OllamaClientConfig

Creates a reusable `RestClient` bean.

```java
@Configuration
public class OllamaClientConfig {

    @Bean
    public RestClient ollamaRestClient(
            @Value("${ai.providers.ollama.base-url}") String baseUrl) {

        return RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }
}
```

Why use a Spring bean?

- Centralizes HTTP client configuration.
- Makes the client injectable into services.
- Avoids creating a new client for every request.
- Supports future configuration such as timeouts and interceptors.

### Provider Abstraction

Instead of coupling application logic directly to Ollama, define interfaces.

**ChatProvider.java**

```java
public interface ChatProvider {
    String chat(String prompt);
}
```

**EmbeddingProvider.java**

```java
public interface EmbeddingProvider {
    double[] embed(String text);
}
```

These interfaces define what the application needs without exposing the implementation details of a particular provider.

### OllamaModelService

The Ollama implementation uses the injected `RestClient` to call:

- `/api/chat` for chat generation.
- `/api/embed` for embedding generation.

It implements both interfaces:

```java
public class OllamaModelService
        implements ChatProvider, EmbeddingProvider {
    // Provider-specific implementation
}
```

The service constructs the provider request, sends it through `RestClient`, parses the JSON response using Jackson, and returns the result to the application.

This separates provider-specific HTTP communication from the business logic.

---

## 7. REST API Endpoints

The provider integration exposes the following endpoints through `ModelProviderController`.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/ai/providers/chat` | Generate a chat response |
| POST | `/api/ai/providers/embedding` | Generate an embedding vector |
| POST | `/api/ai/providers/similarity` | Compare two text embeddings |

### Chat API

Request:

```json
{
  "prompt": "Explain AC04 in payment processing."
}
```

### Embedding API

Request:

```json
{
  "text": "AC04 means account closed."
}
```

The response provides the embedding dimensions and a preview of the generated vector.

### Similarity API

Request:

```json
{
  "text1": "AC04 means account closed.",
  "text2": "The beneficiary account has been closed."
}
```

The application generates embeddings for both texts and calculates cosine similarity.

For the final application architecture, reuse the existing `VectorMath.cosineSimilarity()` implementation from Day 3 instead of duplicating mathematical logic inside the controller.

---

## 8. Why Provider Abstraction Matters

Imagine our application initially uses Ollama.

Later, the organization decides to use a hosted provider for chat generation while continuing to use Ollama for embeddings.

Without abstraction, provider-specific implementation details can spread across controllers and business services.

With abstraction:

```text
             Controller
                  |
                  v
        Application Service
             /        \
            v          v
      ChatProvider  EmbeddingProvider
            |          |
            v          v
       Hosted AI     Ollama
       Chat Model    Embedding Model
```

The application depends on interfaces rather than concrete provider implementations.

### SOLID Principles

**Dependency Inversion Principle (DIP)**

High-level business logic should depend on abstractions rather than concrete provider classes.

**Interface Segregation Principle (ISP)**

Keep interfaces focused. A chat consumer should not be forced to depend on embedding operations, and vice versa.

This makes provider implementations easier to replace and test.

---

## 9. Enterprise Considerations

A production-grade AI integration needs more than a successful HTTP request.

Important considerations:

1. **Timeouts:** Avoid requests waiting indefinitely for a model response.
2. **Bounded retries:** Retry transient failures with appropriate backoff and jitter.
3. **Circuit breaker:** Prevent repeated calls to an unhealthy provider.
4. **Fallback:** Switch providers where an approved fallback is available.
5. **Secrets management:** Never hardcode API keys. Use environment variables or an approved secrets manager.
6. **Observability:** Monitor latency, failures, token usage, and provider availability.
7. **Data privacy:** Ensure sensitive payment information is handled according to organizational policies.
8. **Model compatibility:** A change in embedding model may require regenerating stored document embeddings.

### Important Payment-Domain Rule

An LLM must not be treated as the authoritative source of payment status.

For example, if a customer asks whether a payment was successful:

- Fetch the actual status from the payment service.
- Use the LLM to explain the result in understandable language.
- Never allow a generated response to replace verified payment data.

---

## 10. Testing and Debugging

Start the Spring Boot application:

```bash
mvn spring-boot:run
```

Check the Ollama runtime:

```bash
ollama list
curl http://localhost:11434/api/version
```

Run tests:

```bash
mvn clean test
```

If an endpoint fails, check:

- Is the Ollama server running?
- Are the requested models installed?
- Is the base URL correct?
- Do the configured model names match `ollama list`?
- Is the response JSON being parsed correctly?
- Are the provider and application logs reporting an error?

---

## 11. Key Takeaways

- A provider exposes models; a model performs inference.
- Chat models generate text, while embedding models generate numerical vectors.
- Ollama provides a convenient local model runtime for development.
- Spring `RestClient` allows Java applications to communicate with HTTP-based model APIs.
- Interfaces help isolate application logic from provider implementations.
- DIP and ISP improve maintainability and provider flexibility.
- Embedding model changes can require re-embedding existing documents.
- AI-generated content must never replace authoritative payment-system data.

---

## 12. Interview Questions

1. What is the difference between an AI provider and an AI model?
2. What is the difference between a chat model and an embedding model?
3. How does a Java application communicate with an LLM?
4. What are the advantages and disadvantages of hosted and local models?
5. Why should an application use a `ChatProvider` interface instead of directly depending on an Ollama implementation?
6. Explain Dependency Inversion Principle with an AI provider example.
7. Why can changing an embedding model affect an existing vector database?
8. How would you implement retries, timeouts, circuit breakers, and provider fallback?
9. Can an application use one provider for chat and another for embeddings?
10. Why should an LLM not be the authoritative source of payment status?

---

## 13. Completion Checklist

- [ ] Understand provider vs model.
- [ ] Understand chat vs embedding models.
- [ ] Understand hosted vs local inference.
- [ ] Install and test Ollama.
- [ ] Configure Ollama in Spring Boot.
- [ ] Create `RestClient` configuration.
- [ ] Create `ChatProvider` and `EmbeddingProvider`.
- [ ] Implement Ollama provider integration.
- [ ] Expose and test REST endpoints.
- [ ] Understand DIP and ISP in provider abstraction.
- [ ] Understand enterprise reliability and payment-data safety.

**Day 4 Status:** LLM and Embedding Model Providers — concepts, provider architecture, and hands-on integration.

**Next chapter:** Day 5 – Spring AI Project Setup and Core Architecture.