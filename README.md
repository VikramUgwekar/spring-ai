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
| Provider | any OpenAI-compatible endpoint (OpenAI, Azure, Ollama, vLLM ...) |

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

No key is committed. The backend reads everything from the environment:

| Variable | Default | Meaning |
| -------- | ------- | ------- |
| `OPENAI_API_KEY` | _empty_ | API key of the provider |
| `OPENAI_BASE_URL` | `https://api.openai.com` | point this at Ollama, vLLM, Azure or any OpenAI-compatible gateway |
| `CHAT_MODEL` | `gpt-4o-mini` | chat model name |
| `EMBEDDING_MODEL` | `text-embedding-3-small` | embedding model name |
| `IMAGE_MODEL` | `gpt-image-1` | image model name |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | allowed frontend origins |

Until a provider is configured, `GET /api/status` reports `configured: false` and the model-backed
endpoints answer `503` with a `ProblemDetail` instead of failing obscurely. The UI shows that state in
its header.

## Running it

Backend (port 8080):

```bash
cd backend
export OPENAI_API_KEY=sk-...      # PowerShell: $env:OPENAI_API_KEY="sk-..."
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
