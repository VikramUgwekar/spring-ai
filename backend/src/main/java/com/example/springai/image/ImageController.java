package com.example.springai.image;

import com.example.springai.config.ModelAvailability;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Use case: image generation. A second model type behind the same {@code call(prompt)} shape.
 */
@RestController
@RequestMapping("/api/images")
public class ImageController {

    private final ImageModel imageModel;
    private final ModelAvailability availability;

    ImageController(ImageModel imageModel, ModelAvailability availability) {
        this.imageModel = imageModel;
        this.availability = availability;
    }

    @PostMapping
    GeneratedImage generate(@Valid @RequestBody ImageRequest request) {
        availability.requireConfigured();
        // For now, image generation primarily works with OpenAI
        // Other providers may be added as they support image generation
        var response = imageModel.call(new ImagePrompt(request.prompt()));
        var image = response.getResult().getOutput();
        return new GeneratedImage(image.getUrl(), image.getB64Json());
    }

    record ImageRequest(@NotBlank String prompt, String size) {
        String sizeOrDefault() {
            return size == null || size.isBlank() ? "1024x1024" : size;
        }
    }

    record GeneratedImage(String url, String b64Json) {
    }
}
