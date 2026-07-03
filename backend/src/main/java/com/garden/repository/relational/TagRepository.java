package com.garden.repository.relational;

import com.garden.entity.relational.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TagRepository extends JpaRepository<Tag, UUID> {

    Optional<Tag> findByNameAndUserId(String name, UUID userId);

    List<Tag> findByUserId(UUID userId);
}
