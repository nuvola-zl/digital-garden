package com.garden.entity.relational;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "daily_reviews", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "note_id", "review_date"}))
@Data
public class DailyReview {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "note_id", nullable = false)
    private UUID noteId;

    @Column(name = "review_date", nullable = false)
    private LocalDate reviewDate;

    @Column(length = 20)
    private String status = "PENDING";

    @Column(name = "ai_question", columnDefinition = "TEXT")
    private String aiQuestion;

    @Column(name = "user_answer", columnDefinition = "TEXT")
    private String userAnswer;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
