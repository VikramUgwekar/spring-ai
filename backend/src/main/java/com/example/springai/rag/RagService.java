package com.example.springai.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Retrieval (the "read" half of RAG). {@link RetrievalAugmentationAdvisor} composes the modular RAG
 * pipeline: optional query transformation/expansion, retrieval from the vector store and
 * augmentation of the user prompt with the retrieved context.
 */
@Service
public class RagService {

    private final ChatClient.Builder chatClientBuilder;
    private final VectorStore vectorStore;

    RagService(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        this.chatClientBuilder = chatClientBuilder;
        this.vectorStore = vectorStore;
    }

    public RagAnswer answer(String question, int topK, double similarityThreshold, boolean advanced) {
        var advisorBuilder = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .vectorStore(vectorStore)
                        .topK(topK)
                        .similarityThreshold(similarityThreshold)
                        .build())
                .queryAugmenter(ContextualQueryAugmenter.builder()
                        .allowEmptyContext(false)
                        .build());

        if (advanced) {
            advisorBuilder
                    .queryTransformers(RewriteQueryTransformer.builder()
                            .chatClientBuilder(chatClientBuilder.clone())
                            .build())
                    .queryExpander(MultiQueryExpander.builder()
                            .chatClientBuilder(chatClientBuilder.clone())
                            .numberOfQueries(3)
                            .build());
        }

        var response = chatClientBuilder.build().prompt()
                .user(question)
                .advisors(advisorBuilder.build())
                .call()
                .chatClientResponse();

        List<Source> sources = retrievedDocuments(response.context()).stream()
                .map(document -> new Source(String.valueOf(document.getMetadata().get("source")),
                        document.getScore(),
                        excerpt(document.getText())))
                .toList();

        return new RagAnswer(Objects.requireNonNull(response.chatResponse()).getResult().getOutput().getText(), sources);
    }

    public List<Source> search(String query, int topK) {
        return vectorStore.similaritySearch(SearchRequest.builder().query(query).topK(topK).build())
                .stream()
                .map(document -> new Source(String.valueOf(document.getMetadata().get("source")),
                        document.getScore(),
                        excerpt(document.getText())))
                .toList();
    }

    @SuppressWarnings("unchecked")
    private static List<Document> retrievedDocuments(Map<String, Object> context) {
        Object documents = context.get(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT);
        return documents instanceof List<?> list ? (List<Document>) list : List.of();
    }

    private static String excerpt(String text) {
        if (text == null) {
            return "";
        }
        String normalized = text.replaceAll("\\s+", " ").trim();
        return normalized.length() <= 240 ? normalized : normalized.substring(0, 240) + "...";
    }

    public record Source(String source, Double score, String excerpt) {
    }

    public record RagAnswer(String answer, List<Source> sources) {
    }
}
