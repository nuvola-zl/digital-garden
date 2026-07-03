package com.garden.repository.relational;

import com.garden.entity.relational.NoteTag;
import com.garden.entity.relational.NoteTagId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface NoteTagRepository extends JpaRepository<NoteTag, NoteTagId> {

    @Modifying
    @Query("DELETE FROM NoteTag nt WHERE nt.id.noteId = :noteId")
    void deleteByNoteId(@Param("noteId") UUID noteId);
}
