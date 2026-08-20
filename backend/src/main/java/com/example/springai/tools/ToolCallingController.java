package com.example.springai.tools;

import com.example.springai.config.ModelAvailability;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tools")
public class ToolCallingController {

    private final ChatClient chatClient;
    private final OrderTools orderTools;
    private final ModelAvailability availability;

    ToolCallingController(ChatClient chatClient, OrderTools orderTools, ModelAvailability availability) {
        this.chatClient = chatClient;
        this.orderTools = orderTools;
        this.availability = availability;
    }

    @PostMapping
    ToolAnswer ask(@Valid @RequestBody ToolRequest request) {
        availability.requireConfigured();
        var response = chatClient.prompt()
                .system("Use the provided tools to answer questions about orders. Never invent order data.")
                .user(request.question())
                .tools(orderTools)
                .call()
                .chatResponse();
        return new ToolAnswer(response.getResult().getOutput().getText(), orderTools.listOrderIds());
    }

    record ToolRequest(@NotBlank String question) {
    }

    record ToolAnswer(String answer, List<String> knownOrderIds) {
    }
}
