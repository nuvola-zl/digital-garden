package com.garden.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface AiService {

    List<String> extractTags(String content);

    String generateSummary(String content);

    List<Map<String, Object>> suggestRelatedNotes(UUID noteId);

    List<Float> embedding(String text);

    List<String> generateReviewQuestions(UUID noteId);
}
