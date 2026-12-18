package com.document.repository;

import com.document.model.DocumentApproval;
import com.document.util.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApprovalRepository extends JpaRepository<DocumentApproval, Long> {
    List<DocumentApproval> findAllByOrderByRequestedAtDesc();
    List<DocumentApproval> findByDocumentIdOrderByRequestedAtDesc(Long documentId);
    List<DocumentApproval> findByStatusOrderByRequestedAtDesc(ApprovalStatus status);
}
