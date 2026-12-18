package com.document.service;

import com.document.model.AuditTrail;
import com.document.model.Document;
import com.document.model.User;
import com.document.repository.AuditRepository;
import com.document.util.AuditAction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditService {

    private final AuditRepository auditRepository;

    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @Transactional
    public AuditTrail log(Document document, User user, AuditAction action, String ipAddress, String details) {
        AuditTrail entry = new AuditTrail();
        entry.setDocument(document);
        entry.setUser(user);
        entry.setAction(action);
        entry.setTimestamp(LocalDateTime.now());
        entry.setIpAddress(ipAddress == null || ipAddress.isBlank() ? "127.0.0.1" : ipAddress);
        entry.setDetails(details);
        return auditRepository.save(entry);
    }

    public List<AuditTrail> findRecent() {
        return auditRepository.findTop100ByOrderByTimestampDesc();
    }

    public List<AuditTrail> findByDocument(Long documentId) {
        return auditRepository.findByDocumentIdOrderByTimestampDesc(documentId);
    }

    public List<AuditTrail> findByAction(AuditAction action) {
        return auditRepository.findByActionOrderByTimestampDesc(action);
    }
}
