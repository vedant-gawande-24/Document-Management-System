package com.document.service;

import com.document.model.Document;
import com.document.model.DocumentApproval;
import com.document.model.User;
import com.document.repository.ApprovalRepository;
import com.document.repository.DocumentRepository;
import com.document.util.ApprovalStatus;
import com.document.util.AuditAction;
import com.document.util.DocumentStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApprovalService {

    private final ApprovalRepository approvalRepository;
    private final DocumentRepository documentRepository;
    private final AuditService auditService;

    public ApprovalService(ApprovalRepository approvalRepository,
                           DocumentRepository documentRepository,
                           AuditService auditService) {
        this.approvalRepository = approvalRepository;
        this.documentRepository = documentRepository;
        this.auditService = auditService;
    }

    public List<DocumentApproval> findAll() {
        return approvalRepository.findAllByOrderByRequestedAtDesc();
    }

    public List<DocumentApproval> findByDocument(Long documentId) {
        return approvalRepository.findByDocumentIdOrderByRequestedAtDesc(documentId);
    }

    @Transactional
    public DocumentApproval requestApproval(Document document, User requester, String comments, String ip) {
        DocumentApproval approval = new DocumentApproval();
        approval.setDocument(document);
        approval.setRequestedBy(requester);
        approval.setStatus(ApprovalStatus.PENDING);
        approval.setRequestedAt(LocalDateTime.now());
        approval.setComments(comments);

        document.setStatus(DocumentStatus.UNDER_REVIEW);
        document.setUpdatedAt(LocalDateTime.now());
        documentRepository.save(document);

        DocumentApproval saved = approvalRepository.save(approval);
        auditService.log(document, requester, AuditAction.REQUEST_APPROVAL, ip,
                "Submitted document for approval review");
        return saved;
    }

    @Transactional
    public DocumentApproval decide(Long approvalId, boolean approve, String comments, User approver, String ip) {
        DocumentApproval approval = approvalRepository.findById(approvalId)
                .orElseThrow(() -> new IllegalArgumentException("Approval request not found: " + approvalId));
        approval.setApprovedBy(approver);
        approval.setApprovedAt(LocalDateTime.now());
        approval.setStatus(approve ? ApprovalStatus.APPROVED : ApprovalStatus.REJECTED);
        if (comments != null && !comments.isBlank()) {
            approval.setComments(comments.trim());
        }

        Document doc = approval.getDocument();
        doc.setStatus(approve ? DocumentStatus.APPROVED : DocumentStatus.DRAFT);
        doc.setUpdatedAt(LocalDateTime.now());
        documentRepository.save(doc);

        DocumentApproval saved = approvalRepository.save(approval);
        auditService.log(doc, approver,
                approve ? AuditAction.APPROVE_DOCUMENT : AuditAction.REJECT_DOCUMENT,
                ip,
                (approve ? "Approved" : "Rejected") + " document: " + (comments == null ? "" : comments));
        return saved;
    }
}
