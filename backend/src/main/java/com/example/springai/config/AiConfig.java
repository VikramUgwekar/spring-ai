package com.example.springai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AiConfig {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        You are the assistant of a Spring AI showcase application.
                        Answer concisely and mention Spring AI concepts when they are relevant.
                        """)
                .build();
    }

    /**
     * In-memory vector store: zero infrastructure, good enough to demo RAG.
     * Swap for {@code spring-ai-starter-vector-store-pgvector} (or Redis, Qdrant, ...) in production.
     * Only created if EmbeddingModel is available.
     */
    @Bean
    VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    @Bean
    ChatMemory chatMemory(ChatMemoryRepository repository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(repository)
                .maxMessages(20)
                .build();
    }

    /**
     * Mark OpenAI embedding model as @Primary when selected
     */
    @Bean
    @Primary
    @ConditionalOnProperty(name = "spring.ai.model.embedding.text", havingValue = "openai", matchIfMissing = true)
    EmbeddingModel primaryOpenAiEmbeddingModel(EmbeddingModel openAiEmbeddingModel) {
        return openAiEmbeddingModel;
    }

    /**
     * Mark Google GenAI embedding model as @Primary when selected
     */
    @Bean
    @Primary
    @ConditionalOnProperty(name = "spring.ai.model.embedding.text", havingValue = "google-genai")
    EmbeddingModel primaryGoogleGenAiEmbeddingModel(EmbeddingModel googleGenAiTextEmbedding) {
        return googleGenAiTextEmbedding;
    }
}
