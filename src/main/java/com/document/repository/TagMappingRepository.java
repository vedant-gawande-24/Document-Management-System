package com.document.repository;

import com.document.model.DocumentTagMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TagMappingRepository extends JpaRepository<DocumentTagMapping, Long> {
    List<DocumentTagMapping> findByDocumentId(Long documentId);
    List<DocumentTagMapping> findByTagNameIgnoreCase(String tagName);
    void deleteByDocumentId(Long documentId);
}
