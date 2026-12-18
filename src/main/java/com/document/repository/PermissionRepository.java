package com.document.repository;

import com.document.model.DocumentPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PermissionRepository extends JpaRepository<DocumentPermission, Long> {
    List<DocumentPermission> findByDocumentIdOrderByGrantedAtDesc(Long documentId);
    List<DocumentPermission> findByUserId(Long userId);
    Optional<DocumentPermission> findByDocumentIdAndUserId(Long documentId, Long userId);
}
