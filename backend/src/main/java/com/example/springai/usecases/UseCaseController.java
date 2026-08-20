package com.example.springai.usecases;

import com.example.springai.config.ModelAvailability;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Metadata that the Angular UI uses to render one explained demo per Spring AI use case.
 */
@RestController
@RequestMapping("/api")
public class UseCaseController {

    private final ModelAvailability availability;
    private final String chatModel;
    private final String embeddingModel;

    UseCaseController(ModelAvailability availability,
                      @Value("${spring.ai.model.chat:openai}") String aiProvider,
                      @Value("${spring.ai.model.embedding.text:openai}") String embeddingProvider,
                      @Value("${spring.ai.openai.chat.model:unset}") String openaiChatModel,
                      @Value("${spring.ai.openai.embedding.model:unset}") String openaiEmbeddingModel,
                      @Value("${spring.ai.anthropic.chat.model:unset}") String anthropicChatModel,
                      @Value("${spring.ai.google.genai.chat.model:unset}") String googleChatModel,
                      @Value("${spring.ai.google.genai.embedding.text.model:unset}") String googleEmbeddingModel) {
        this.availability = availability;
        // Select model name based on provider
        this.chatModel = switch (aiProvider.toLowerCase()) {
            case "openai" -> openaiChatModel;
            case "anthropic" -> anthropicChatModel;
            case "google-genai" -> googleChatModel;
            default -> openaiChatModel;
        };
        // Select embedding model based on provider
        this.embeddingModel = switch (embeddingProvider.toLowerCase()) {
            case "openai" -> openaiEmbeddingModel;
            case "google-genai" -> googleEmbeddingModel;
            default -> openaiEmbeddingModel;
        };
    }

    @GetMapping("/status")
    Status status() {
        return new Status(availability.isConfigured(), availability.getProvider(), chatModel, embeddingModel);
    }

    @GetMapping("/use-cases")
    List<UseCase> useCases() {
        return List.of(
                new UseCase("chat", "Chat completion",
                        """
                        The ChatClient is a fluent, provider-independent facade over a chat model. \
                        Switching from OpenAI to Anthropic, Ollama or Bedrock is a dependency and \
                        property change - the Java code stays the same.""",
                        "POST /api/chat",
                        """
                        String answer = chatClient.prompt()
                                .user(question)
                                .call()
                                .content();"""),
                new UseCase("streaming", "Streaming responses",
                        """
                        stream().content() returns a Flux<String> of tokens, exposed here as \
                        server-sent events so the UI renders the answer while it is generated.""",
                        "POST /api/chat/stream",
                        """
                        Flux<String> tokens = chatClient.prompt()
                                .user(question)
                                .stream()
                                .content();"""),
                new UseCase("prompt-template", "Prompt templates",
                        """
                        Prompts live in templates with named placeholders instead of string \
                        concatenation, which keeps wording reviewable and reusable.""",
                        "POST /api/chat/template",
                        """
                        chatClient.prompt()
                                .system(s -> s.text("Answer in {language}.").param("language", language))
                                .user(u -> u.text("Explain {topic}.").param("topic", topic))
                                .call();"""),
                new UseCase("memory", "Conversational memory",
                        """
                        A ChatMemory advisor replays the last N messages of a conversation id, so \
                        follow-up questions resolve without resending the transcript by hand.""",
                        "POST /api/chat/memory",
                        """
                        chatClient.prompt()
                                .user(message)
                                .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                                .call();"""),
                new UseCase("structured-output", "Structured output",
                        """
                        entity(Type.class) attaches the JSON schema of the target type to the prompt \
                        and converts the reply into a record - ideal for generating test data.""",
                        "POST /api/structured/list",
                        """
                        List<TestCustomer> customers = chatClient.prompt()
                                .user("Generate 5 customers from Germany")
                                .call()
                                .entity(new ParameterizedTypeReference<List<TestCustomer>>() {});"""),
                new UseCase("embeddings", "Embeddings and similarity",
                        """
                        EmbeddingModel turns text into vectors. Cosine similarity over those vectors \
                        is the retrieval primitive behind RAG, deduplication and clustering.""",
                        "POST /api/embeddings/similarity",
                        """
                        float[] vector = embeddingModel.embed(text);
                        List<float[]> vectors = embeddingModel.embed(candidates);"""),
                new UseCase("tool-calling", "Tool (function) calling",
                        """
                        Annotate a Java method with @Tool and the model can call it. Spring AI \
                        generates the schema, executes the method and returns the result to the model.""",
                        "POST /api/tools",
                        """
                        @Tool(description = "Look up an order by id")
                        Order getOrder(@ToolParam(description = "Order id") String orderId) { ... }

                        chatClient.prompt().user(question).tools(orderTools).call();"""),
                new UseCase("rag-ingestion", "RAG ingestion",
                        """
                        Read documents (text, markdown, PDF/Office via Tika), split them into chunks \
                        with TokenTextSplitter, then embed and store them in a VectorStore.""",
                        "POST /api/rag/documents",
                        """
                        List<Document> chunks = new TokenTextSplitter().apply(reader.get());
                        vectorStore.add(chunks);"""),
                new UseCase("rag-query", "RAG question answering",
                        """
                        RetrievalAugmentationAdvisor is the modular RAG pipeline: query rewrite and \
                        expansion, retrieval from the vector store, then augmentation of the prompt \
                        with the retrieved context. Answers come back with their sources.""",
                        "POST /api/rag/query",
                        """
                        var advisor = RetrievalAugmentationAdvisor.builder()
                                .documentRetriever(VectorStoreDocumentRetriever.builder()
                                        .vectorStore(vectorStore).topK(4).similarityThreshold(0.4).build())
                                .queryAugmenter(ContextualQueryAugmenter.builder()
                                        .allowEmptyContext(false).build())
                                .build();

                        chatClient.prompt().user(question).advisors(advisor).call();"""),
                new UseCase("vector-search", "Vector search",
                        """
                        The vector store can also be queried directly, which is the quickest way to \
                        debug why a RAG answer did or did not find a document.""",
                        "GET /api/rag/search",
                        """
                        vectorStore.similaritySearch(SearchRequest.builder()
                                .query(query).topK(4).build());"""),
                new UseCase("image", "Image generation",
                        """
                        Image models follow the same call(prompt) shape as chat models, so options and \
                        observability work the same way. Currently supports OpenAI-compatible providers.""",
                        "POST /api/images",
                        """
                        imageModel.call(new ImagePrompt(prompt));"""));
    }

    record UseCase(String id, String title, String description, String endpoint, String snippet) {
    }

    record Status(boolean configured, String provider, String chatModel, String embeddingModel) {
    }
}
