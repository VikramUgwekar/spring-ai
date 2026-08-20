# spring-ai

A runnable teaching project for **Spring AI**: a Spring Boot 4 / Java 25 backend that implements the
main Spring AI use cases (including a modular RAG pipeline) and an Angular frontend that explains and
exercises each one.

## Stack

| Part     | Technology                                                     |
| -------- | -------------------------------------------------------------- |
| Backend  | Java 25, Spring Boot 4.1, Spring AI 2.0, Maven                  |
| Frontend | Angular 22 (standalone components, signals), TypeScript          |
| Vector store | `SimpleVectorStore` (in-memory, swap for pgvector/Redis/etc.) |
| Provider | OpenAI, Anthropic Claude, Google GenAI |

## Use cases demonstrated

| Use case | Endpoint | Spring AI building block |
| -------- | -------- | ------------------------ |
| Chat completion | `POST /api/chat` | `ChatClient` |
| Streaming | `POST /api/chat/stream` | `ChatClient.stream()` + SSE |
| Prompt templates | `POST /api/chat/template` | templated system/user messages |
| Conversational memory | `POST /api/chat/memory` | `MessageChatMemoryAdvisor`, `MessageWindowChatMemory` |
| Structured output | `POST /api/structured/entity`, `POST /api/structured/list` | `entity(...)`, `ParameterizedTypeReference` |
| Embeddings and similarity | `POST /api/embeddings`, `POST /api/embeddings/similarity` | `EmbeddingModel` |
| Tool (function) calling | `POST /api/tools` | `@Tool`, `@ToolParam` |
| RAG ingestion | `POST /api/rag/documents`, `POST /api/rag/documents/upload` | `MarkdownDocumentReader`, `TikaDocumentReader`, `TokenTextSplitter`, `VectorStore` |
| RAG question answering | `POST /api/rag/query` | `RetrievalAugmentationAdvisor`, `VectorStoreDocumentRetriever`, `RewriteQueryTransformer`, `MultiQueryExpander` |
| Vector search | `GET /api/rag/search` | `VectorStore.similaritySearch` |
| Image generation | `POST /api/images` | `ImageModel`, `ImagePrompt` |
| Catalog and status | `GET /api/use-cases`, `GET /api/status` | metadata the UI renders |

`GET /api/use-cases` returns the explanation and the code snippet of every use case, so the Angular UI
always documents the code that is actually running.

## Configuration

No key is committed. The backend reads everything from the environment. The project now supports multiple AI providers:

### Provider Selection

| Variable | Default | Meaning |
| -------- | ------- | ------- |
| `AI_PROVIDER` | `openai` | Chat AI provider to use: `openai`, `anthropic`, `google-genai` |
| `EMBEDDING_PROVIDER` | `openai` | Embedding AI provider to use: `openai`, `google-genai` |

### OpenAI Configuration (including OpenAI-compatible servers)

| Variable | Default | Meaning |
| -------- | ------- | ------- |
| `OPENAI_API_KEY` | _empty_ | OpenAI API key |
| `OPENAI_BASE_URL` | `https://api.openai.com` | point this at Ollama, vLLM, Azure or any OpenAI-compatible gateway |
| `CHAT_MODEL` | `gpt-4o-mini` | chat model name |
| `EMBEDDING_MODEL` | `text-embedding-3-small` | embedding model name |
| `IMAGE_MODEL` | `gpt-image-1` | image model name |

### Anthropic Claude Configuration

| Variable | Default | Meaning |
| -------- | ------- | ------- |
| `ANTHROPIC_API_KEY` | _empty_ | Anthropic API key |
| `ANTHROPIC_BASE_URL` | `api.anthropic.com` | Anthropic API base URL |
| `CHAT_MODEL` | `claude-3-5-sonnet-20241022` | Claude model name |

### Google GenAI (Gemini Developer API) Configuration

| Variable | Default | Meaning |
| -------- | ------- | ------- |
| `GOOGLE_GENAI_API_KEY` | _empty_ | Google GenAI API key |
| `GOOGLE_GENAI_PROJECT_ID` | _empty_ | Google Cloud project ID (required for embeddings) |
| `GOOGLE_GENAI_LOCATION` | `us-central1` | Google Cloud region |
| `CHAT_MODEL` | `gemini-2.5-flash` | Gemini chat model name |
| `EMBEDDING_MODEL` | `text-embedding-004` | Gemini embedding model name |

**Google GenAI (Gemini Developer API) - Chat Only:**
```bash
cd backend
export AI_PROVIDER=google-genai
export EMBEDDING_PROVIDER=openai  # Use OpenAI for embeddings
export GOOGLE_GENAI_API_KEY=...
export OPENAI_API_KEY=...  # Required for embeddings
mvn spring-boot:run
```

**Google GenAI (Gemini Developer API) - Chat + RAG (Full Google GenAI):**
```bash
cd backend
export AI_PROVIDER=google-genai
export EMBEDDING_PROVIDER=google-genai
export GOOGLE_GENAI_API_KEY=...
export GOOGLE_GENAI_PROJECT_ID=your-project-id  # Required for embeddings
export GOOGLE_GENAI_LOCATION=us-central1
mvn spring-boot:run
```

### Common Configuration

| Variable | Default | Meaning |
| -------- | ------- | ------- |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | allowed frontend origins |

Until a provider is configured, `GET /api/status` reports `configured: false` and the model-backed
endpoints answer `503` with a `ProblemDetail` instead of failing obscurely. The UI shows that state in
its header.

## Running it

Backend (port 8080):

**OpenAI (default):**
```bash
cd backend
export OPENAI_API_KEY=sk-...      # PowerShell: $env:OPENAI_API_KEY="sk-..."
mvn spring-boot:run
```

**Anthropic Claude:**
```bash
cd backend
export AI_PROVIDER=anthropic
export ANTHROPIC_API_KEY=sk-ant-...
mvn spring-boot:run
```

**Google GenAI (Gemini Developer API):**
```bash
cd backend
export AI_PROVIDER=google-genai
export GOOGLE_GENAI_API_KEY=...
mvn spring-boot:run
```



Frontend (port 4200, proxies `/api` to the backend via `frontend/proxy.conf.json`):

```bash
cd frontend
npm install
npm start
```

Then open http://localhost:4200.

## Tests

```bash
cd backend && mvn test     # includes RAG ingestion/retrieval tests with a deterministic local embedding model
cd frontend && npm test    # Angular component tests (vitest)
```

The backend tests never call a provider: `HashingEmbeddingModel` replaces the real `EmbeddingModel`, so
ingestion, chunking and vector search are verified offline.

## Knowledge base

`backend/src/main/resources/knowledge-base/*.md` explains Spring AI, RAG patterns and tooling. On
startup (when a provider is configured) those files are chunked, embedded and stored, so the RAG demo
can answer questions about the project itself.
