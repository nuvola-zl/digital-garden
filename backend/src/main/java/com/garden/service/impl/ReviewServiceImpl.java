package com.garden.service.impl;

import com.garden.entity.relational.DailyReview;
import com.garden.entity.relational.Note;
import com.garden.exception.BusinessException;
import com.garden.repository.relational.DailyReviewRepository;
import com.garden.repository.relational.NoteRepository;
import com.garden.security.SecurityUtil;
import com.garden.service.AiService;
import com.garden.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final DailyReviewRepository reviewRepository;
    private final NoteRepository noteRepository;
    private final AiService aiService;

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTodayReviews() {
        UUID userId = SecurityUtil.getCurrentUserId();
        return reviewRepository.findByUserIdAndReviewDate(userId, LocalDate.now()).stream()
                .map(r -> {
                    Note note = noteRepository.findById(r.getNoteId()).orElse(null);
                    return Map.<String, Object>of(
                            "reviewId", r.getId(),
                            "noteId", r.getNoteId(),
                            "noteTitle", note != null ? note.getTitle() : "未知笔记",
                            "status", r.getStatus(),
                            "aiQuestion", r.getAiQuestion() != null ? r.getAiQuestion() : "",
                            "userAnswer", r.getUserAnswer() != null ? r.getUserAnswer() : "");
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void completeReview(UUID reviewId, String answer) {
        DailyReview review = loadOwned(reviewId);
        review.setStatus("REVIEWED");
        review.setUserAnswer(answer);
        reviewRepository.save(review);
    }

    @Override
    @Transactional
    public void skipReview(UUID reviewId) {
        DailyReview review = loadOwned(reviewId);
        review.setStatus("SKIPPED");
        reviewRepository.save(review);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getReviewStats() {
        UUID userId = SecurityUtil.getCurrentUserId();
        long total = reviewRepository.countByUserId(userId);
        long reviewed = reviewRepository.countByUserIdAndStatus(userId, "REVIEWED");
        return Map.of(
                "total", total,
                "reviewed", reviewed,
                "pending", total - reviewed,
                "completionRate", total == 0 ? 0 : Math.round((double) reviewed / total * 100));
    }

    @Override
    @Transactional
    public void generateDailyReviewsForCurrentUser() {
        UUID userId = SecurityUtil.getCurrentUserId();
        LocalDate today = LocalDate.now();
        if (reviewRepository.existsByUserIdAndReviewDate(userId, today)) {
            return;
        }
        List<Note> candidates = noteRepository.findReviewCandidates(userId);
        if (candidates.isEmpty()) {
            candidates = noteRepository.findRandomNotesByAuthor(userId, 5);
        }
        for (Note note : candidates) {
            DailyReview review = new DailyReview();
            review.setUserId(userId);
            review.setNoteId(note.getId());
            review.setReviewDate(today);
            review.setStatus("PENDING");
            try {
                List<String> questions = aiService.generateReviewQuestions(note.getId());
                review.setAiQuestion(questions.isEmpty() ? "回顾这篇笔记的核心观点？" : questions.get(0));
            } catch (Exception e) {
                review.setAiQuestion("回顾这篇笔记的核心观点？");
            }
            reviewRepository.save(review);
        }
    }

    private DailyReview loadOwned(UUID reviewId) {
        DailyReview review = reviewRepository.findById(reviewId).orElseThrow(() -> new BusinessException("复习记录不存在"));
        if (!review.getUserId().equals(SecurityUtil.getCurrentUserId())) {
            throw new BusinessException(403, "无权操作");
        }
        return review;
    }
}
