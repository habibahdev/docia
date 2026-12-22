package com.habibahdev.docsia.documentation.entity;

import com.habibahdev.docsia.documentation.entity.enums.IndexingStatus;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "documentation_version")
public class DocumentationVersion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String technology;

    @Column(nullable = false, length = 30)
    private String version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IndexingStatus status = IndexingStatus.PENDING;

    protected DocumentationVersion() {}

    public DocumentationVersion(String technology, String version) {
        this.technology = Objects.requireNonNull(technology);
        this.version = Objects.requireNonNull(version);
    }

    public void startIndexing() {
        status = IndexingStatus.INDEXING;
    }

    public void markReady() {
        status = IndexingStatus.READY;
    }

    public void markFailed() {
        status = IndexingStatus.FAILED;
    }

    public Long getId() {
        return id;
    }

    public String getTechnology() {
        return technology;
    }

    public String getVersion() {
        return version;
    }

    public IndexingStatus getStatus() {
        return status;
    }
}
