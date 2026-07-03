package com.garden.entity.relational;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoteTagId implements Serializable {

    @Column(name = "note_id")
    private UUID noteId;

    @Column(name = "tag_id")
    private UUID tagId;
}
