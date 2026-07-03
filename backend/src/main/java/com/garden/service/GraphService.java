package com.garden.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface GraphService {

    List<Map<String, Object>> getCurrentUserNodes();

    List<Map<String, Object>> getCurrentUserRelations();

    List<Map<String, Object>> getNeighbors(UUID noteId);

    Map<String, Object> findShortestPath(UUID from, UUID to);

    Map<String, Object> getGraphStats();

    List<Map<String, Object>> findIsolatedNodes();
}
