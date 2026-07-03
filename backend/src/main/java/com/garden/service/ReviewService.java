package com.garden.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ReviewService {

    List<Map<String, Object>> getTodayReviews();

    void completeReview(UUID reviewId, String answer);

    void skipReview(UUID reviewId);

    Map<String, Object> getReviewStats();

    void generateDailyReviewsForCurrentUser();
}
