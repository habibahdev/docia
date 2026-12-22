package com.habibahdev.docsia.documentation.repository;

import com.habibahdev.docsia.documentation.entity.DocumentationVersion;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentationVersionRepository extends JpaRepository<DocumentationVersion, Long> {
  Optional<DocumentationVersion> findByTechnologyAndVersion(String technology, String version);
}
