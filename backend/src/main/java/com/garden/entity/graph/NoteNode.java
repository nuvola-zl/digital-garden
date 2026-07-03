package com.garden.entity.graph;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

import java.util.UUID;

@Node("Note")
@Data
public class NoteNode {

    @Id
    private UUID id;

    @Property("title")
    private String title;
}
