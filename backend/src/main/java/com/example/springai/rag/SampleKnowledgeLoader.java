package com.example.springai.rag;

import com.example.springai.config.ModelAvailability;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Ingests the bundled knowledge base on startup so the RAG demo has something to answer from.
 */
@Component
@ConditionalOnProperty(name = "app.rag.load-samples", matchIfMissing = true)
class SampleKnowledgeLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleKnowledgeLoader.class);

    private final IngestionService ingestionService;
    private final ModelAvailability availability;

    SampleKnowledgeLoader(IngestionService ingestionService, ModelAvailability availability) {
        this.ingestionService = ingestionService;
        this.availability = availability;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!availability.isConfigured()) {
            log.warn("Skipping sample ingestion: no model provider configured");
            return;
        }
        if (!availability.isEmbeddingConfigured()) {
            log.warn("Skipping sample ingestion: no embedding model configured (requires OpenAI API key)");
            return;
        }
        Resource[] resources = new PathMatchingResourcePatternResolver()
                .getResources("classpath:knowledge-base/*.md");
        for (Resource resource : resources) {
            String markdown = resource.getContentAsString(StandardCharsets.UTF_8);
            int chunks = ingestionService.ingestMarkdown(markdown, resource.getFilename());
            log.info("Ingested {} ({} chunks)", resource.getFilename(), chunks);
        }
    }
}
