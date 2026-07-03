package com.garden.service.impl;

import com.garden.ai.AiClient;
import com.garden.entity.dto.NoteCreateRequest;
import com.garden.entity.dto.NoteUpdateRequest;
import com.garden.entity.dto.SemanticSearchRequest;
import com.garden.entity.graph.NoteNode;
import com.garden.entity.relational.Note;
import com.garden.exception.BusinessException;
import com.garden.repository.graph.NoteNodeRepository;
import com.garden.repository.relational.NoteRepository;
import com.garden.security.SecurityUtil;
import com.garden.service.LinkSyncService;
import com.garden.service.NoteService;
import com.garden.service.VectorUtils;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final NoteNodeRepository noteNodeRepository;
    private final LinkSyncService linkSyncService;
    private final AiClient aiClient;

    @Override
    @Transactional
    public Map<String, Object> createNote(NoteCreateRequest request) {
        UUID userId = SecurityUtil.getCurrentUserId();
        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setContent(request.getContent() != null ? request.getContent() : "");
        note.setContentPlain(extractPlainText(note.getContent()));
        note.setAuthorId(userId);
        noteRepository.save(note);

        syncGraph(userId, note);
        linkSyncService.syncAfterSave(note);

        return Map.of("id", note.getId(), "title", note.getTitle(), "createdAt", note.getCreatedAt());
    }

    @Override
    @Transactional
    public void updateNote(UUID id, NoteUpdateRequest request) {
        Note note = loadOwnedNote(id);
        if (request.getTitle() != null) {
            note.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            note.setContent(request.getContent());
            note.setContentPlain(extractPlainText(request.getContent()));
        }
        noteRepository.save(note);
        syncGraph(note.getAuthorId(), note);
        linkSyncService.syncAfterSave(note);
    }

    @Override
    @Transactional
    public void deleteNote(UUID id) {
        Note note = loadOwnedNote(id);
        note.setDeleted(true);
        noteRepository.save(note);
        noteNodeRepository.deleteAllLinksByNoteId(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getNoteDetail(UUID id) {
        Note note = noteRepository.findById(id).orElseThrow(() -> new BusinessException("笔记不存在"));
        checkOwner(note);
        return Map.of(
                "id", note.getId(),
                "title", note.getTitle(),
                "content", note.getContent(),
                "authorId", note.getAuthorId(),
                "createdAt", note.getCreatedAt(),
                "updatedAt", note.getUpdatedAt(),
                "outgoingLinks", noteRepository.findOutgoingLinks(id),
                "incomingLinks", noteRepository.findIncomingLinks(id)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> listNotes(String keyword, Pageable pageable) {
        UUID userId = SecurityUtil.getCurrentUserId();
        Page<Note> page = (keyword != null && !keyword.isBlank())
                ? noteRepository.searchByKeyword(userId, keyword, pageable)
                : noteRepository.findByAuthorIdAndDeletedFalse(userId, pageable);

        List<Map<String, Object>> list = page.getContent().stream()
                .map(n -> Map.<String, Object>of(
                        "id", n.getId(),
                        "title", n.getTitle(),
                        "updatedAt", n.getUpdatedAt()))
                .collect(Collectors.toList());

        return Map.of(
                "content", list,
                "totalElements", page.getTotalElements(),
                "totalPages", page.getTotalPages(),
                "currentPage", page.getNumber());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> semanticSearch(SemanticSearchRequest request) {
        UUID userId = SecurityUtil.getCurrentUserId();
        List<Float> vector = aiClient.embed(request.getQuery());
        if (vector.isEmpty()) {
            throw new BusinessException(503, "语义搜索需要配置 AI_API_KEY");
        }
        return noteRepository.findSimilarNotes(userId, VectorUtils.toPgVector(vector), request.getLimit());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, List<Map<String, Object>>> getNoteLinks(UUID id) {
        loadOwnedNote(id);
        return Map.of(
                "outgoing", noteRepository.findOutgoingLinks(id),
                "incoming", noteRepository.findIncomingLinks(id));
    }

    private Note loadOwnedNote(UUID id) {
        Note note = noteRepository.findById(id).orElseThrow(() -> new BusinessException("笔记不存在"));
        checkOwner(note);
        if (Boolean.TRUE.equals(note.getDeleted())) {
            throw new BusinessException("笔记已删除");
        }
        return note;
    }

    private void checkOwner(Note note) {
        if (!note.getAuthorId().equals(SecurityUtil.getCurrentUserId())) {
            throw new BusinessException(403, "无权操作");
        }
    }

    private void syncGraph(UUID userId, Note note) {
        noteNodeRepository.upsertNoteForUser(userId, note.getId(), note.getTitle());
        NoteNode node = new NoteNode();
        node.setId(note.getId());
        node.setTitle(note.getTitle());
        noteNodeRepository.save(node);
    }

    private String extractPlainText(String htmlOrMarkdown) {
        if (htmlOrMarkdown == null) {
            return "";
        }
        return Jsoup.parse(htmlOrMarkdown).text();
    }
}
