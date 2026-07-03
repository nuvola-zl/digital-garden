package com.garden.repository.relational;

import com.garden.entity.relational.DailyReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface DailyReviewRepository extends JpaRepository<DailyReview, UUID> {

    List<DailyReview> findByUserIdAndReviewDate(UUID userId, LocalDate reviewDate);

    boolean existsByUserIdAndReviewDate(UUID userId, LocalDate reviewDate);

    long countByUserId(UUID userId);

    long countByUserIdAndStatus(UUID userId, String status);
}
