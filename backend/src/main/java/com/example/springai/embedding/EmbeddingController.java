package com.example.springai.embedding;

import com.example.springai.config.ModelAvailability;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Use case: embeddings. The same model that powers RAG retrieval can be used directly for
 * semantic similarity, clustering or deduplication.
 */
@RestController
@RequestMapping("/api/embeddings")
public class EmbeddingController {

    private final EmbeddingModel embeddingModel;
    private final ModelAvailability availability;

    EmbeddingController(EmbeddingModel embeddingModel, ModelAvailability availability) {
        this.embeddingModel = embeddingModel;
        this.availability = availability;
    }

    @PostMapping
    EmbeddingSummary embed(@Valid @RequestBody EmbedRequest request) {
        availability.requireConfigured();
        float[] vector = embeddingModel.embed(request.text());
        List<Float> preview = new ArrayList<>();
        for (int i = 0; i < Math.min(8, vector.length); i++) {
            preview.add(vector[i]);
        }
        return new EmbeddingSummary(vector.length, preview);
    }

    @PostMapping("/similarity")
    List<Match> similarity(@Valid @RequestBody SimilarityRequest request) {
        availability.requireConfigured();
        float[] query = embeddingModel.embed(request.query());
        List<float[]> candidates = embeddingModel.embed(request.candidates());
        return IntStream.range(0, request.candidates().size())
                .mapToObj(i -> new Match(request.candidates().get(i), cosine(query, candidates.get(i))))
                .sorted(Comparator.comparingDouble(Match::score).reversed())
                .toList();
    }

    private static double cosine(float[] a, float[] b) {
        double dot = 0;
        double normA = 0;
        double normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    record EmbedRequest(@NotBlank String text) {
    }

    record SimilarityRequest(@NotBlank String query, @NotEmpty List<String> candidates) {
    }

    record EmbeddingSummary(int dimensions, List<Float> preview) {
    }

    record Match(String text, double score) {
    }
}
