package com.garden.controller;

import com.garden.entity.dto.*;
import com.garden.service.NoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @PostMapping
    public Result<Map<String, Object>> create(@RequestBody @Valid NoteCreateRequest request) {
        return Result.success(noteService.createNote(request));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable UUID id, @RequestBody NoteUpdateRequest request) {
        noteService.updateNote(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable UUID id) {
        noteService.deleteNote(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable UUID id) {
        return Result.success(noteService.getNoteDetail(id));
    }

    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20, sort = "updatedAt", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return Result.success(noteService.listNotes(keyword, pageable));
    }

    @PostMapping("/search/semantic")
    public Result<List<Map<String, Object>>> semanticSearch(@RequestBody @Valid SemanticSearchRequest request) {
        return Result.success(noteService.semanticSearch(request));
    }

    @GetMapping("/{id}/links")
    public Result<Map<String, List<Map<String, Object>>>> getLinks(@PathVariable UUID id) {
        return Result.success(noteService.getNoteLinks(id));
    }
}
