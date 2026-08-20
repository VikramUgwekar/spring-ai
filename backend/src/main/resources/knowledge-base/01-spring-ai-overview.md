# Spring AI overview

Spring AI is the Spring portfolio project for building AI applications in Java. It applies the
familiar Spring idioms - portable abstractions, auto-configuration, starters and observability - to
generative AI, so that swapping a model provider is a matter of changing a dependency and a few
properties instead of rewriting application code.

## Core abstractions

- **ChatModel / ChatClient**: `ChatModel` is the low level provider abstraction. `ChatClient` is the
  fluent, recommended API: `chatClient.prompt().user(question).call().content()`.
- **EmbeddingModel**: converts text into float vectors used for semantic search.
- **ImageModel, AudioTranscriptionModel, SpeechModel, ModerationModel**: the same request/response
  shape for other modalities.
- **VectorStore**: a portable interface over vector databases (PGvector, Redis, Qdrant, Milvus,
  Chroma, Pinecone, Azure AI Search, ...) plus `SimpleVectorStore` for in-memory demos and tests.
- **Advisors**: interceptors around a `ChatClient` call. Memory, RAG, logging and safety guards are
  all implemented as advisors.
- **Tools**: Java methods annotated with `@Tool` that the model may invoke during a conversation.

## Supported providers

OpenAI, Azure OpenAI, Anthropic, Google Vertex AI and Gemini, Amazon Bedrock, Mistral AI, Ollama,
Hugging Face, Groq, DeepSeek, MiniMax, Moonshot, ZhiPu AI, Oracle OCI, Postgres ML and any
OpenAI-compatible endpoint. Because the abstractions are provider neutral, the same controller code
runs against a local Ollama model in development and a hosted model in production.

## Starters

Add exactly one model starter and one vector store starter, for example
`spring-ai-starter-model-openai` and `spring-ai-starter-vector-store-pgvector`. Auto-configuration
then contributes `ChatModel`, `EmbeddingModel`, `ChatClient.Builder` and `VectorStore` beans that are
configured entirely through `spring.ai.*` properties.

## Observability

Every model and vector store call is instrumented with Micrometer observations: latency, token usage,
model name and the RAG retrieval steps show up in metrics and traces without extra code.
