package com.habibahdev.docsia.documentation.repository;

import com.habibahdev.docsia.documentation.entity.DocumentationVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DocumentationVersionRepository extends JpaRepository<DocumentationVersion, Long> {
    Optional<DocumentationVersion> findByTechnologyAndVersion(String technology, String version);
}
