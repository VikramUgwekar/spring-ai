package com.example.springai.rag;

import com.example.springai.HashingEmbeddingModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.ai.openai.api-key=test-key",
        "app.rag.load-samples=false"
})
class IngestionAndSearchTests {

    @TestConfiguration
    static class StubEmbeddings {
        @Bean
        @Primary
        EmbeddingModel embeddingModel() {
            return new HashingEmbeddingModel();
        }
    }

    @Autowired
    IngestionService ingestionService;

    @Autowired
    RagService ragService;

    @Test
    void ingestedMarkdownIsRetrievable() {
        int chunks = ingestionService.ingestMarkdown("""
                # Vector stores

                SimpleVectorStore keeps embeddings in memory and is meant for demos and tests.
                """, "vector-stores.md");

        assertThat(chunks).isPositive();

        var results = ragService.search("Which vector store is meant for demos and tests?", 3);

        assertThat(results).isNotEmpty();
        assertThat(results.getFirst().source()).isEqualTo("vector-stores.md");
        assertThat(results.getFirst().excerpt()).contains("SimpleVectorStore");
    }

    @Test
    void plainTextIsChunkedAndTagged() {
        int chunks = ingestionService.ingestText("Spring AI advisors intercept ChatClient calls.", "notes.txt");

        assertThat(chunks).isEqualTo(1);
        assertThat(ragService.search("advisors", 1).getFirst().source()).isEqualTo("notes.txt");
    }
}
