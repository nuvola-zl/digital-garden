package com.garden.repository.graph;

import com.garden.entity.graph.NoteNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface NoteNodeRepository extends Neo4jRepository<NoteNode, UUID> {

    @Query("MERGE (u:User {id: $userId}) MERGE (n:Note {id: $noteId}) SET n.title = $title MERGE (u)-[:OWNS]->(n)")
    void upsertNoteForUser(UUID userId, UUID noteId, String title);

    @Query("MATCH (u:User {id: $userId})-[:OWNS]->(n:Note) RETURN n.id AS id, n.title AS title")
    List<Map<String, Object>> findAllNodesByUser(UUID userId);

    @Query("""
            MATCH (u:User {id: $userId})-[:OWNS]->(a:Note)-[l:LINKS_TO]-(b:Note)<-[:OWNS]-(u)
            RETURN a.id AS source, b.id AS target, l.linkType AS linkType
            """)
    List<Map<String, Object>> findAllRelationsByUser(UUID userId);

    @Query("MATCH (n:Note {id: $noteId})-[l:LINKS_TO]-(neighbor) RETURN neighbor.id AS id, neighbor.title AS title, l.linkType AS linkType")
    List<Map<String, Object>> findNeighbors(UUID noteId);

    @Query("""
            MATCH path = shortestPath((a:Note {id: $from})-[:LINKS_TO*..6]-(b:Note {id: $to}))
            RETURN [node IN nodes(path) | node.title] AS titles, length(path) AS hops
            LIMIT 1
            """)
    List<Map<String, Object>> findShortestPath(UUID from, UUID to);

    @Query("""
            MATCH (u:User {id: $userId})-[:OWNS]->(n:Note)
            OPTIONAL MATCH (n)-[l:LINKS_TO]-()
            RETURN count(DISTINCT n) AS totalNotes, count(DISTINCT l) AS totalLinks
            """)
    Map<String, Object> getGraphStats(UUID userId);

    @Query("""
            MATCH (u:User {id: $userId})-[:OWNS]->(n:Note)
            WHERE NOT (n)-[:LINKS_TO]-()
            RETURN n.id AS id, n.title AS title
            """)
    List<Map<String, Object>> findIsolatedNodes(UUID userId);

    @Query("MATCH (n:Note {id: $noteId})-[l:LINKS_TO]-() DELETE l")
    void deleteAllLinksByNoteId(UUID noteId);

    @Query("""
            MATCH (a:Note {id: $source}), (b:Note {id: $target})
            MERGE (a)-[l:LINKS_TO]->(b)
            SET l.linkType = $type, l.createdAt = datetime()
            """)
    void createLink(UUID source, UUID target, String type);
}
