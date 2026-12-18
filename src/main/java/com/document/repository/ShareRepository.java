package com.document.repository;

import com.document.model.DocumentShare;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ShareRepository extends JpaRepository<DocumentShare, Long> {
    List<DocumentShare> findByDocumentIdOrderBySharedAtDesc(Long documentId);
    List<DocumentShare> findAllByOrderBySharedAtDesc();
    Optional<DocumentShare> findByShareTokenAndActiveTrue(String shareToken);
}
