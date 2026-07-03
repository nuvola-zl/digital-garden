package com.garden.service;

import com.garden.entity.dto.NoteCreateRequest;
import com.garden.entity.dto.NoteUpdateRequest;
import com.garden.entity.dto.SemanticSearchRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface NoteService {

    Map<String, Object> createNote(NoteCreateRequest request);

    void updateNote(UUID id, NoteUpdateRequest request);

    void deleteNote(UUID id);

    Map<String, Object> getNoteDetail(UUID id);

    Map<String, Object> listNotes(String keyword, Pageable pageable);

    List<Map<String, Object>> semanticSearch(SemanticSearchRequest request);

    Map<String, List<Map<String, Object>>> getNoteLinks(UUID id);
}
