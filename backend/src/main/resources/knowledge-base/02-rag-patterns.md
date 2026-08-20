# Retrieval Augmented Generation with Spring AI

RAG grounds a model's answer in your own data. It has two halves: an ingestion (write) pipeline and a
retrieval (read) pipeline.

## Ingestion pipeline

1. **Read** the source with a `DocumentReader`: `TextReader`, `JsonReader`,
   `MarkdownDocumentReader`, `PagePdfDocumentReader` or `TikaDocumentReader` for PDF, Word,
   PowerPoint and HTML.
2. **Transform** the documents. `TokenTextSplitter` splits text into token-sized chunks; typical
   chunk sizes are 300 to 800 tokens. Chunks that are too large dilute the retrieved context, chunks
   that are too small lose meaning. `KeywordMetadataEnricher` and `SummaryMetadataEnricher` can add
   metadata that improves filtering.
3. **Write** the chunks with `vectorStore.add(chunks)`. The vector store calls the `EmbeddingModel`
   for each chunk and stores the vector next to the text and its metadata.

Re-ingesting the same source twice duplicates chunks unless you delete the previous ones first, so
production pipelines usually key documents by a stable id or a source metadata filter.

## Retrieval pipeline

`RetrievalAugmentationAdvisor` implements a modular RAG pipeline with four stages:

- **Pre-retrieval**: `RewriteQueryTransformer` rewrites a conversational question into a search
  query, `TranslationQueryTransformer` normalises the language and `MultiQueryExpander` asks the
  model for several variations of the query to improve recall.
- **Retrieval**: `VectorStoreDocumentRetriever` performs the similarity search. `topK` controls how
  many chunks are returned and `similarityThreshold` (0.0 to 1.0) drops weak matches. A
  `filterExpression` restricts retrieval by metadata, which is how multi-tenant RAG is implemented.
- **Post-retrieval**: `DocumentPostProcessor` implementations rerank or compress the retrieved
  documents before they reach the prompt.
- **Generation**: `ContextualQueryAugmenter` injects the retrieved documents into the prompt. With
  `allowEmptyContext(false)` the model is instructed to say that it does not know when nothing was
  retrieved, which is the main defence against hallucinated answers.

The retrieved documents are placed in the response context under
`RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT`, which is how an application shows citations.

## Choosing a vector store

`SimpleVectorStore` keeps vectors in memory and can persist them to a JSON file; it is meant for
demos and tests. For production use PGvector when you already run Postgres, Redis for low latency, or
a dedicated store such as Qdrant or Milvus for large corpora.
