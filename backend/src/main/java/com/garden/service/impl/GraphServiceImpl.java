package com.garden.service.impl;

import com.garden.repository.graph.NoteNodeRepository;
import com.garden.security.SecurityUtil;
import com.garden.service.GraphService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GraphServiceImpl implements GraphService {

    private final NoteNodeRepository noteNodeRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getCurrentUserNodes() {
        return noteNodeRepository.findAllNodesByUser(SecurityUtil.getCurrentUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getCurrentUserRelations() {
        return noteNodeRepository.findAllRelationsByUser(SecurityUtil.getCurrentUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getNeighbors(UUID noteId) {
        return noteNodeRepository.findNeighbors(noteId);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> findShortestPath(UUID from, UUID to) {
        List<Map<String, Object>> rows = noteNodeRepository.findShortestPath(from, to);
        if (rows.isEmpty()) {
            return Map.of("found", false, "path", List.of(), "hops", 0);
        }
        Map<String, Object> row = rows.get(0);
        return Map.of(
                "found", true,
                "path", row.getOrDefault("titles", List.of()),
                "hops", row.getOrDefault("hops", 0));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getGraphStats() {
        return noteNodeRepository.getGraphStats(SecurityUtil.getCurrentUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> findIsolatedNodes() {
        return noteNodeRepository.findIsolatedNodes(SecurityUtil.getCurrentUserId());
    }
}
