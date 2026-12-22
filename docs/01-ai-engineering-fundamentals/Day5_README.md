# Day 5 – Spring AI Introduction and First LLM Integration

## 1. Objective

The objective of Day 5 was to understand how Spring AI simplifies integration between Java/Spring Boot applications and Large Language Models (LLMs).

We also integrated our first LLM into the **Enterprise AI Payment Assistant** using Spring AI and Ollama with the Qwen3 model.

By the end of this day, we learned how to:
- Understand the purpose and architecture of Spring AI.
- Understand `ChatModel`, `ChatClient`, `Prompt`, and `ChatResponse`.
- Configure Spring AI with Ollama.
- Understand Spring AI auto-configuration.
- Understand the role of the Spring AI BOM.
- Build a REST API that communicates with an LLM.
- Identify common configuration and response-debugging issues.

---

## 2. What is Spring AI?

Spring AI is an application framework that provides abstractions and integrations for building AI-powered applications using the Spring ecosystem.

Without Spring AI, developers may need to:
- Create HTTP requests manually.
- Handle provider-specific request and response formats.
- Manage authentication and API configurations.
- Parse LLM responses.
- Implement provider-specific integration logic.

Spring AI provides common abstractions that reduce this integration complexity.

### Why do we need Spring AI?

Consider a Java application that needs to communicate with different LLM providers.

Without an abstraction layer, switching providers may require significant changes to application code.

With Spring AI, application code can use common interfaces while provider-specific implementations handle communication with the underlying LLM.

**Important:** Spring AI standardizes common integration patterns, but provider capabilities and configurations can still differ.

---

## 3. Spring AI Architecture

The high-level execution flow:

```text
Client
  |
  v
REST Controller
  |
  v
AIChatService
  |
  v
ChatClient
  |
  v
ChatModel Interface
  |
  v
OllamaChatModel
  |
  v
Ollama Runtime
  |
  v
Qwen3 LLM
```

### Components explained

| Component | Responsibility |
|---|---|
| ChatClient | High-level fluent API used by application code to interact with an LLM. |
| ChatModel | Core abstraction representing a chat model. |
| OllamaChatModel | Provider-specific implementation for communicating with Ollama. |
| Ollama | Runtime that serves locally hosted LLMs. |
| Qwen3 | Actual language model generating the response. |

### Important relationship

`ChatClient` delegates model interaction through the `ChatModel` abstraction.

`OllamaChatModel` is one implementation of that abstraction.

This separation helps reduce provider-specific dependencies in application services.

---

## 4. Important Spring AI Concepts

### 4.1 ChatModel

`ChatModel` is a core Spring AI abstraction for interacting with chat-based language models.

It provides a common interface that different provider implementations can implement.

For example:
- OllamaChatModel
- OpenAiChatModel
- Other provider-specific ChatModel implementations

### 4.2 ChatClient

`ChatClient` is a higher-level API that makes interaction with chat models easier through a fluent programming style.

Example:

```java
String answer = chatClient.prompt()
        .user("What is Spring AI?")
        .call()
        .content();
```

Explanation:

- `prompt()` starts building a prompt.
- `user()` adds the user's message.
- `call()` performs a synchronous model call.
- `content()` extracts the generated text.

### 4.3 Prompt

A prompt is the input supplied to an LLM.

It can contain:
- System instructions.
- User messages.
- Conversation context.

The quality and structure of the prompt influence the generated response.

### 4.4 ChatResponse

`ChatResponse` represents the response returned by a chat model.

It contains the model result and associated metadata.

It is useful when we need more than just the generated text, such as finish reason and token usage when provided by the model integration.

---

## 5. Spring AI Dependency Management

We introduced the Spring AI BOM in `pom.xml`.

```xml
<properties>
    <java.version>21</java.version>
    <spring-ai.version>2.1.0</spring-ai.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>${spring-ai.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

We also added the Ollama starter:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-ollama</artifactId>
</dependency>
```

### What is a BOM?

BOM stands for **Bill of Materials**.

It centrally manages compatible dependency versions.

Important points:
- BOM does not add dependencies to the project by itself.
- It manages versions for dependencies that we declare.
- It helps avoid manually specifying versions for every Spring AI dependency.
- It reduces dependency-version conflicts.

---

## 6. Spring AI Configuration

We preserved our existing Day 4 custom provider configuration and added Spring AI configuration separately.

```yaml
spring:
  application:
    name: enterprise-ai-payment-assistant
  ai:
    ollama:
      base-url: ${ai.providers.ollama.base-url}
      chat:
        model: ${ai.providers.ollama.chat-model}
        think: false
        temperature: ${ai.providers.ollama.options.temperature}
        num-predict: ${ai.providers.ollama.options.num-predict}

server:
  port: 8081

logging:
  level:
    root: INFO
    com.enterprise.paymentassistant: DEBUG

ai:
  providers:
    ollama:
      base-url: http://localhost:11434
      chat-model: qwen3:4b
      embedding-model: nomic-embed-text
      options:
        temperature: 0.3
        num-predict: 500
```

### Why keep two configuration sections?

`ai.providers.ollama` is our application's custom configuration.

It preserves the provider abstraction and configuration introduced earlier.

`spring.ai.ollama` is used by Spring AI's Ollama integration.

This separation allows our application-specific provider configuration to remain independent of Spring AI's auto-configuration properties.

---

## 7. Spring Boot Auto-Configuration

Spring AI integrates with Spring Boot auto-configuration.

When the required starter is added:

1. Maven resolves the starter and its transitive dependencies.
2. Spring Boot discovers the relevant auto-configuration classes.
3. Auto-configuration evaluates the available dependencies and configuration properties.
4. Required beans are created conditionally.
5. Application components can inject the configured beans.

**Important:** Adding a starter does not dynamically generate Java classes. It makes the required libraries and auto-configuration available to the application.

---

## 8. First AI REST API Integration

We created a REST API that accepts a question and returns an LLM-generated answer.

### Example request

```http
POST /api/ai/chat
Content-Type: application/json
```

```json
{
  "question": "What is the difference between pacs.008 and pacs.009?"
}
```

### Example response

```json
{
  "question": "What is the difference between pacs.008 and pacs.009?",
  "answer": "Generated answer from the configured LLM",
  "provider": "OLLAMA",
  "model": "qwen3:4b"
}
```

The exact response content depends on the model and its generation settings.

### Application flow

```text
HTTP Request
     |
     v
AIChatController
     |
     v
AIChatService
     |
     v
ChatClient
     |
     v
OllamaChatModel
     |
     v
Ollama Runtime
     |
     v
Qwen3
     |
     v
Generated Response
     |
     v
HTTP Response
```

---

## 9. Synchronous Execution

In our current implementation, we used:

```java
chatClient.prompt()
        .user(message)
        .call()
        .content();
```

This is a synchronous operation.

The calling thread waits until the model response is available.

### Enterprise implication

If an LLM takes several seconds to respond:
- The request-processing thread remains occupied.
- Thread-pool utilization increases.
- High concurrent traffic can reduce throughput.
- Thread-pool exhaustion can become a concern.

This is particularly important for enterprise applications where LLM response latency may be unpredictable.

---

## 10. Troubleshooting and Debugging

During integration, we encountered two important issues.

### Issue 1: AIChatService bean creation failure

We investigated the Spring dependency injection and configuration setup.

Important debugging areas:
- Check the complete exception stack trace.
- Inspect the deepest `Caused by` exception.
- Verify Spring AI dependencies.
- Verify model configuration.
- Check whether required beans are being created.
- Verify Ollama connectivity.

### Issue 2: Empty LLM answer

The API initially returned an empty answer even though the provider and model were populated.

One area investigated was Qwen3's thinking-mode behavior.

For models that separate thinking output from final answer content, inspect the actual response and metadata rather than assuming that the final content is populated.

Useful debugging code:

```java
ChatResponse response = chatClient.prompt()
        .user(message)
        .call()
        .chatResponse();

String answer = response.getResult()
        .getOutput()
        .getText();

System.out.println("Generated answer: " + answer);

System.out.println(
    "Finish reason: " +
    response.getResult().getMetadata().getFinishReason()
);
```

Also verify Ollama independently:

```bash
ollama list
```

```bash
ollama run qwen3:4b
```

**Debugging principle:** Isolate whether the issue originates in the LLM runtime, provider configuration, Spring AI integration, or application response mapping.

---

## 11. Enterprise Payment Assistant – Architecture Considerations

Our capstone is an Enterprise AI Payment Assistant.

The assistant should initially be designed as a read-only system.

Important security principles:

1. Authenticate users before processing requests.
2. Authorize access to payment information.
3. Retrieve only data the authenticated user is allowed to access.
4. Do not allow the LLM to independently execute financial transactions.
5. Keep payment execution inside deterministic Java business services.
6. Validate all inputs and outputs.
7. Maintain audit logs for relevant operations.
8. Never treat an AI-generated recommendation as an authorization decision.

The LLM should assist with understanding and explaining payment information, not replace payment authorization and processing controls.

---

## 12. Key Learnings

By completing Day 5, we established the first working AI integration in our Spring Boot application.

Key takeaways:

- Spring AI provides common abstractions for integrating LLMs.
- `ChatClient` provides a fluent application-facing API.
- `ChatModel` is the core model abstraction.
- Provider-specific implementations handle communication with their respective LLM runtimes.
- Spring AI starters provide dependencies and auto-configuration.
- BOM manages dependency versions.
- Synchronous model calls block the calling thread.
- Enterprise AI applications require strong security and authorization boundaries.
- LLM response debugging requires inspecting both content and metadata.

---

## 13. Day 5 Completion Checklist

- [x] Understand Spring AI fundamentals.
- [x] Understand ChatModel and ChatClient.
- [x] Understand Prompt and ChatResponse.
- [x] Configure Spring AI with Ollama.
- [x] Add Spring AI dependencies and BOM.
- [x] Integrate the first AI chat REST endpoint.
- [x] Understand Spring Boot auto-configuration.
- [x] Understand synchronous model execution.
- [x] Investigate LLM response and configuration issues.
- [x] Complete Day 5 assessment.

**Assessment Score: 77/100**

**Status: Day 5 Completed**

---

## 14. Interview Revision Questions

1. What is Spring AI, and why do we need it?
2. What is the difference between ChatModel and ChatClient?
3. How does ChatClient communicate with Ollama?
4. What happens internally when we invoke `call().content()`?
5. What is Spring Boot auto-configuration?
6. What is a BOM, and why is it useful?
7. How can we switch LLM providers with minimal application changes?
8. What are the implications of synchronous LLM calls?
9. How would you troubleshoot an empty LLM response?
10. How would you design a secure, read-only AI assistant for payment systems?

---

**Next: Day 6 – Continue with the next topic in the original 30-Day Spring AI learning roadmap.**