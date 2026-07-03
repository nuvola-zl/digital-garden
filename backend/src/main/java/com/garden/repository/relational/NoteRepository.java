package com.garden.repository.relational;

import com.garden.entity.relational.Note;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface NoteRepository extends JpaRepository<Note, UUID> {

    Page<Note> findByAuthorIdAndDeletedFalse(UUID authorId, Pageable pageable);

    Optional<Note> findByTitleAndAuthorIdAndDeletedFalse(String title, UUID authorId);

    @Query(value = """
            SELECT n.* FROM notes n
            WHERE n.author_id = :userId AND n.is_deleted = false
              AND (n.title ILIKE '%' || :keyword || '%' OR n.content_plain ILIKE '%' || :keyword || '%')
            """,
            countQuery = """
            SELECT count(*) FROM notes n
            WHERE n.author_id = :userId AND n.is_deleted = false
              AND (n.title ILIKE '%' || :keyword || '%' OR n.content_plain ILIKE '%' || :keyword || '%')
            """,
            nativeQuery = true)
    Page<Note> searchByKeyword(@Param("userId") UUID userId, @Param("keyword") String keyword, Pageable pageable);

    @Query(value = """
            SELECT n.id AS id, n.title AS title, n.content_plain AS contentplain,
                   (1 - (n.embedding <=> CAST(:queryVector AS vector))) AS similarity
            FROM notes n
            WHERE n.author_id = :userId AND n.is_deleted = false AND n.embedding IS NOT NULL
            ORDER BY n.embedding <=> CAST(:queryVector AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<Map<String, Object>> findSimilarNotes(@Param("userId") UUID userId,
                                               @Param("queryVector") String queryVector,
                                               @Param("limit") int limit);

    @Modifying
    @Query(value = "UPDATE notes SET embedding = CAST(:vector AS vector), updated_at = now() WHERE id = :id", nativeQuery = true)
    void updateEmbedding(@Param("id") UUID id, @Param("vector") String vector);

    @Modifying
    @Query(value = "DELETE FROM note_links WHERE source_note_id = :noteId", nativeQuery = true)
    void deleteNoteLinks(@Param("noteId") UUID noteId);

    @Modifying
    @Query(value = """
            INSERT INTO note_links (id, source_note_id, target_note_id, link_type, anchor_text, created_at)
            VALUES (gen_random_uuid(), :source, :target, :type, :anchor, now())
            ON CONFLICT (source_note_id, target_note_id) DO NOTHING
            """, nativeQuery = true)
    void insertNoteLink(@Param("source") UUID source,
                        @Param("target") UUID target,
                        @Param("type") String type,
                        @Param("anchor") String anchor);

    @Query(value = """
            SELECT n.id AS id, n.title AS title, l.link_type AS linkType, l.anchor_text AS anchorText
            FROM note_links l JOIN notes n ON l.target_note_id = n.id
            WHERE l.source_note_id = :id
            """, nativeQuery = true)
    List<Map<String, Object>> findOutgoingLinks(@Param("id") UUID id);

    @Query(value = """
            SELECT n.id AS id, n.title AS title, l.link_type AS linkType, l.anchor_text AS anchorText
            FROM note_links l JOIN notes n ON l.source_note_id = n.id
            WHERE l.target_note_id = :id
            """, nativeQuery = true)
    List<Map<String, Object>> findIncomingLinks(@Param("id") UUID id);

    @Query(value = """
            SELECT * FROM notes
            WHERE author_id = :userId AND is_deleted = false
              AND updated_at > CURRENT_DATE - INTERVAL '7 days'
            ORDER BY RANDOM() LIMIT 5
            """, nativeQuery = true)
    List<Note> findReviewCandidates(@Param("userId") UUID userId);

    @Query(value = """
            SELECT * FROM notes
            WHERE author_id = :userId AND is_deleted = false
            ORDER BY RANDOM() LIMIT :limit
            """, nativeQuery = true)
    List<Note> findRandomNotesByAuthor(@Param("userId") UUID userId, @Param("limit") int limit);
}
