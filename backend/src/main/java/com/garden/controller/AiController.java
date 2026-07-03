package com.garden.controller;

import com.garden.entity.dto.AiSuggestRequest;
import com.garden.entity.dto.Result;
import com.garden.service.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/tags")
    public Result<List<String>> extractTags(@RequestBody @Valid AiSuggestRequest request) {
        return Result.success(aiService.extractTags(request.getContent()));
    }

    @PostMapping("/summary")
    public Result<String> generateSummary(@RequestBody @Valid AiSuggestRequest request) {
        return Result.success(aiService.generateSummary(request.getContent()));
    }

    @PostMapping("/related/{noteId}")
    public Result<List<Map<String, Object>>> suggestRelated(@PathVariable UUID noteId) {
        return Result.success(aiService.suggestRelatedNotes(noteId));
    }

    @PostMapping("/embedding")
    public Result<List<Float>> embedding(@RequestBody Map<String, String> body) {
        return Result.success(aiService.embedding(body.get("text")));
    }

    @GetMapping("/daily-questions/{noteId}")
    public Result<List<String>> generateReviewQuestions(@PathVariable UUID noteId) {
        return Result.success(aiService.generateReviewQuestions(noteId));
    }
}
