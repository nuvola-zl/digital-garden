package com.garden.entity.relational;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "note_tags")
@Data
public class NoteTag {

    @EmbeddedId
    private NoteTagId id;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
