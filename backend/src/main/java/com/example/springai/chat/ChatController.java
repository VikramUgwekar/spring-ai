package com.example.springai.chat;

import com.example.springai.config.ModelAvailability;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * Use cases: plain chat, streaming chat, prompt templates and conversational memory.
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;
    private final ModelAvailability availability;

    ChatController(ChatClient chatClient, ChatMemory chatMemory, ModelAvailability availability) {
        this.chatClient = chatClient;
        this.chatMemory = chatMemory;
        this.availability = availability;
    }

    @PostMapping
    ChatAnswer chat(@Valid @RequestBody ChatRequest request) {
        availability.requireConfigured();
        var response = chatClient.prompt()
                .user(request.message())
                .options(ChatOptions.builder().temperature(request.temperatureOrDefault()))
                .call()
                .chatResponse();
        var usage = response.getMetadata().getUsage();
        return new ChatAnswer(response.getResult().getOutput().getText(),
                response.getMetadata().getModel(),
                usage == null ? null : usage.getTotalTokens());
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<String> stream(@Valid @RequestBody ChatRequest request) {
        availability.requireConfigured();
        return chatClient.prompt()
                .user(request.message())
                .stream()
                .content();
    }

    /**
     * Prompt templates keep the wording of a prompt out of Java string concatenation:
     * placeholders are rendered by Spring AI before the call.
     */
    @PostMapping("/template")
    ChatAnswer template(@Valid @RequestBody TemplateRequest request) {
        availability.requireConfigured();
        String content = chatClient.prompt()
                .system(system -> system.text("""
                        You explain software topics to a {audience} audience.
                        Always answer in {language} and use at most {sentences} sentences.
                        """)
                        .param("audience", request.audience())
                        .param("language", request.language())
                        .param("sentences", request.sentences()))
                .user(user -> user.text("Explain {topic}.").param("topic", request.topic()))
                .call()
                .content();
        return new ChatAnswer(content, null, null);
    }

    /**
     * Conversational memory: the advisor replays the last messages of {@code conversationId}
     * so the model can resolve follow-up questions like "and what about the second one?".
     */
    @PostMapping("/memory")
    ChatAnswer withMemory(@Valid @RequestBody ConversationRequest request) {
        availability.requireConfigured();
        String content = chatClient.prompt()
                .user(request.message())
                .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .advisors(advisors -> advisors.param(ChatMemory.CONVERSATION_ID, request.conversationId()))
                .call()
                .content();
        return new ChatAnswer(content, null, null);
    }

    @GetMapping("/memory")
    List<Map<String, String>> history(@RequestParam String conversationId) {
        return chatMemory.get(conversationId).stream()
                .map(message -> Map.of("role", message.getMessageType().getValue(), "text", message.getText()))
                .toList();
    }

    @DeleteMapping("/memory")
    void clearHistory(@RequestParam String conversationId) {
        chatMemory.clear(conversationId);
    }

    record ChatRequest(@NotBlank String message, Double temperature) {
        Double temperatureOrDefault() {
            return temperature == null ? 0.7 : temperature;
        }
    }

    record TemplateRequest(@NotBlank String topic,
                           @NotBlank String audience,
                           @NotBlank String language,
                           int sentences) {
    }

    record ConversationRequest(@NotBlank String conversationId, @NotBlank String message) {
    }

    record ChatAnswer(String answer, String model, Integer totalTokens) {
    }
}
