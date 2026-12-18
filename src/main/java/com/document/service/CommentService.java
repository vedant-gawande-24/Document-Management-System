package com.document.service;

import com.document.model.Document;
import com.document.model.DocumentComment;
import com.document.model.User;
import com.document.repository.CommentRepository;
import com.document.util.AuditAction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final AuditService auditService;

    public CommentService(CommentRepository commentRepository, AuditService auditService) {
        this.commentRepository = commentRepository;
        this.auditService = auditService;
    }

    public List<DocumentComment> findByDocument(Long documentId) {
        return commentRepository.findByDocumentIdOrderByCreatedAtDesc(documentId);
    }

    @Transactional
    public DocumentComment addComment(Document document, User user, String text, String ip) {
        DocumentComment c = new DocumentComment();
        c.setDocument(document);
        c.setUser(user);
        c.setComment(text.trim());
        c.setCreatedAt(LocalDateTime.now());
        DocumentComment saved = commentRepository.save(c);
        auditService.log(document, user, AuditAction.ADD_COMMENT, ip, "Added comment on document");
        return saved;
    }
}
