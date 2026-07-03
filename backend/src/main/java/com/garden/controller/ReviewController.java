package com.garden.controller;

import com.garden.entity.dto.Result;
import com.garden.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/today")
    public Result<List<Map<String, Object>>> getTodayReviews() {
        return Result.success(reviewService.getTodayReviews());
    }

    @PostMapping("/{reviewId}/complete")
    public Result<Void> complete(@PathVariable UUID reviewId,
                                 @RequestBody(required = false) Map<String, String> body) {
        String answer = body != null ? body.get("answer") : null;
        reviewService.completeReview(reviewId, answer);
        return Result.success();
    }

    @PostMapping("/{reviewId}/skip")
    public Result<Void> skip(@PathVariable UUID reviewId) {
        reviewService.skipReview(reviewId);
        return Result.success();
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.success(reviewService.getReviewStats());
    }

    @PostMapping("/generate")
    public Result<Void> generateDailyReviews() {
        reviewService.generateDailyReviewsForCurrentUser();
        return Result.success();
    }
}
