package com.garden.service;

import com.garden.ai.AiClient;
import com.garden.entity.relational.Note;
import com.garden.repository.graph.NoteNodeRepository;
import com.garden.repository.relational.NoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkSyncService {

    private static final Pattern BACKLINK_PATTERN = Pattern.compile("\\[\\[(.+?)\\]\\]");

    private final NoteRepository noteRepository;
    private final NoteNodeRepository noteNodeRepository;
    private final AiClient aiClient;

    @Async
    @Transactional
    public void syncAfterSave(Note note) {
        try {
            parseBacklinks(note);
            updateEmbedding(note);
        } catch (Exception e) {
            log.warn("笔记后处理失败 noteId={}", note.getId(), e);
        }
    }

    private void parseBacklinks(Note note) {
        if (note.getContent() == null) {
            return;
        }
        noteRepository.deleteNoteLinks(note.getId());
        noteNodeRepository.deleteAllLinksByNoteId(note.getId());

        List<String> titles = BACKLINK_PATTERN.matcher(note.getContent())
                .results()
                .map(MatchResult::group)
                .map(s -> s.substring(2, s.length() - 2).trim())
                .distinct()
                .collect(Collectors.toList());

        for (String title : titles) {
            noteRepository.findByTitleAndAuthorIdAndDeletedFalse(title, note.getAuthorId())
                    .ifPresent(target -> {
                        if (!target.getId().equals(note.getId())) {
                            noteRepository.insertNoteLink(note.getId(), target.getId(), "MANUAL", title);
                            noteNodeRepository.createLink(note.getId(), target.getId(), "MANUAL");
                        }
                    });
        }
    }

    private void updateEmbedding(Note note) {
        if (note.getContentPlain() == null || note.getContentPlain().isBlank()) {
            return;
        }
        List<Float> embedding = aiClient.embed(note.getContentPlain().substring(0, Math.min(note.getContentPlain().length(), 8000)));
        if (embedding.isEmpty()) {
            return;
        }
        noteRepository.updateEmbedding(note.getId(), VectorUtils.toPgVector(embedding));
    }
}
