package com.example.springai.structured;

import com.example.springai.config.ModelAvailability;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Use case: structured output. {@code entity(...)} makes Spring AI append the JSON schema of the
 * target type to the prompt and deserialize the answer, so controllers work with records - not text.
 */
@RestController
@RequestMapping("/api/structured")
public class StructuredOutputController {

    private final ChatClient chatClient;
    private final ModelAvailability availability;

    StructuredOutputController(ChatClient chatClient, ModelAvailability availability) {
        this.chatClient = chatClient;
        this.availability = availability;
    }

    @PostMapping("/entity")
    TestDataPlan entity(@Valid @RequestBody EntityRequest request) {
        availability.requireConfigured();
        return chatClient.prompt()
                .user(user -> user.text("Design a small test data plan for the domain: {domain}.")
                        .param("domain", request.domain()))
                .call()
                .entity(TestDataPlan.class);
    }

    /**
     * Generic collections need {@link ParameterizedTypeReference} to keep the element type at runtime.
     */
    @PostMapping("/list")
    List<TestCustomer> list(@Valid @RequestBody ListRequest request) {
        availability.requireConfigured();
        return chatClient.prompt()
                .user(user -> user.text("Generate {count} realistic but fictional customers from {country}.")
                        .param("count", request.count())
                        .param("country", request.country()))
                .call()
                .entity(new ParameterizedTypeReference<List<TestCustomer>>() {
                });
    }

    record EntityRequest(@NotBlank String domain) {
    }

    record ListRequest(int count, @NotBlank String country) {
    }

    record TestDataPlan(String domain, List<String> entities, List<String> edgeCases, String notes) {
    }

    record TestCustomer(String name, String email, String country, int age, boolean active) {
    }
}
