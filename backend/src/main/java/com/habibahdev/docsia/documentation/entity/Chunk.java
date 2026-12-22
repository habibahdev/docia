package com.habibahdev.docsia.documentation.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Objects;

@Entity
@Table(name = "chunk")
public class Chunk {
    public static final int EMBEDDING_DIMENSION = 768;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "version_id", nullable = false)
    private DocumentationVersion version;

    @Column(nullable = false, length = 500)
    private String section;

    @Column(name = "source_file", nullable = false, length = 500)
    private String sourceFile;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = EMBEDDING_DIMENSION)
    private float[] embedding;

    protected Chunk() {}

    public Chunk(DocumentationVersion version, String section, String sourceFile, String content) {
        this.version = Objects.requireNonNull(version);
        this.section = Objects.requireNonNull(section);
        this.sourceFile = Objects.requireNonNull(sourceFile);
        this.content = Objects.requireNonNull(content);
    }

    public void assignEmbedding(float[] vector) {
        if (vector == null || vector.length != EMBEDDING_DIMENSION) {
            throw new IllegalArgumentException("Embedding must have " + EMBEDDING_DIMENSION + " values");
        }
        this.embedding = vector.clone();
    }

    public Long  getId() {
        return id;
    }

    public DocumentationVersion getVersion() {
        return version;
    }

    public String getSection() {
        return section;
    }

    public String getSourceFile() {
        return sourceFile;
    }

    public String getContent() {
        return content;
    }

    public float[] getEmbedding() {
        return embedding == null ? null : embedding.clone();
    }
}
