package com.example.springai.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ingestion (the "write" half of RAG): read a source, split it into chunks, embed and store them.
 */
@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    private final VectorStore vectorStore;
    private final TokenTextSplitter splitter = TokenTextSplitter.builder()
            .withChunkSize(400)
            .withMinChunkSizeChars(200)
            .build();

    IngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public int ingestText(String text, String source) {
        return store(List.of(new Document(text, metadata(source, "text"))));
    }

    public int ingestMarkdown(String markdown, String source) {
        var reader = new MarkdownDocumentReader(new ByteArrayResource(markdown.getBytes()),
                MarkdownDocumentReaderConfig.builder()
                        .withIncludeCodeBlock(true)
                        .withAdditionalMetadata(metadata(source, "markdown"))
                        .build());
        return store(reader.get());
    }

    public int ingestFile(MultipartFile file) throws IOException {
        Resource resource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        };
        var documents = new TikaDocumentReader(resource).get();
        documents.forEach(document -> document.getMetadata()
                .putAll(metadata(file.getOriginalFilename(), "upload")));
        return store(documents);
    }

    private int store(List<Document> documents) {
        List<Document> chunks = splitter.apply(documents);
        vectorStore.add(chunks);
        log.info("Ingested {} document(s) as {} chunk(s)", documents.size(), chunks.size());
        return chunks.size();
    }

    private static Map<String, Object> metadata(String source, String kind) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("source", source == null ? "unknown" : source);
        metadata.put("kind", kind);
        return metadata;
    }
}
