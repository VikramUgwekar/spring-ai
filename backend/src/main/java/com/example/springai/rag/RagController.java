package com.example.springai.rag;

import com.example.springai.config.ModelAvailability;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final IngestionService ingestionService;
    private final RagService ragService;
    private final ModelAvailability availability;

    RagController(IngestionService ingestionService, RagService ragService, ModelAvailability availability) {
        this.ingestionService = ingestionService;
        this.ragService = ragService;
        this.availability = availability;
    }

    @PostMapping("/documents")
    IngestResult ingest(@Valid @RequestBody IngestRequest request) {
        availability.requireConfigured();
        int chunks = "markdown".equalsIgnoreCase(request.format())
                ? ingestionService.ingestMarkdown(request.content(), request.source())
                : ingestionService.ingestText(request.content(), request.source());
        return new IngestResult(chunks);
    }

    @PostMapping("/documents/upload")
    IngestResult upload(@RequestPart("file") MultipartFile file) throws IOException {
        availability.requireConfigured();
        if (file.isEmpty()) {
            throw new IllegalArgumentException("The uploaded file is empty");
        }
        return new IngestResult(ingestionService.ingestFile(file));
    }

    @PostMapping("/query")
    RagService.RagAnswer query(@Valid @RequestBody QueryRequest request) {
        availability.requireConfigured();
        return ragService.answer(request.question(), request.topKOrDefault(),
                request.thresholdOrDefault(), request.advanced());
    }

    @GetMapping("/search")
    List<RagService.Source> search(@RequestParam String query,
                                   @RequestParam(defaultValue = "4") int topK) {
        availability.requireConfigured();
        return ragService.search(query, topK);
    }

    record IngestRequest(@NotBlank String content, String source, String format) {
    }

    record QueryRequest(@NotBlank String question, Integer topK, Double similarityThreshold, boolean advanced) {
        int topKOrDefault() {
            return topK == null ? 4 : topK;
        }

        double thresholdOrDefault() {
            return similarityThreshold == null ? 0.4 : similarityThreshold;
        }
    }

    record IngestResult(int chunks) {
    }
}
