package com.document.repository;

import com.document.model.AuditTrail;
import com.document.util.AuditAction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditRepository extends JpaRepository<AuditTrail, Long> {
    List<AuditTrail> findTop100ByOrderByTimestampDesc();
    List<AuditTrail> findByDocumentIdOrderByTimestampDesc(Long documentId);
    List<AuditTrail> findByActionOrderByTimestampDesc(AuditAction action);
}
