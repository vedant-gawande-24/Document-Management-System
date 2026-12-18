package com.document.service;

import com.document.config.MailConfig;
import com.document.model.Document;
import com.document.model.DocumentShare;
import com.document.model.User;
import com.document.repository.ShareRepository;
import com.document.util.AuditAction;
import com.document.util.PermissionLevel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ShareService {

    private final ShareRepository shareRepository;
    private final AuditService auditService;
    private final MailConfig mailConfig;

    public ShareService(ShareRepository shareRepository, AuditService auditService, MailConfig mailConfig) {
        this.shareRepository = shareRepository;
        this.auditService = auditService;
        this.mailConfig = mailConfig;
    }

    public List<DocumentShare> findAll() {
        return shareRepository.findAllByOrderBySharedAtDesc();
    }

    public List<DocumentShare> findByDocument(Long documentId) {
        return shareRepository.findByDocumentIdOrderBySharedAtDesc(documentId);
    }

    public Optional<DocumentShare> findValidByToken(String token) {
        return shareRepository.findByShareTokenAndActiveTrue(token)
                .filter(s -> !s.isExpired() && s.getDocument().isActive());
    }

    @Transactional
    public DocumentShare shareExternal(Document document, String recipientEmail, PermissionLevel level,
                                       int expiryDays, User sharer, String baseUrl, String ip) {
        DocumentShare share = new DocumentShare();
        share.setDocument(document);
        share.setSharedWithEmail(recipientEmail.trim().toLowerCase());
        share.setPermissionLevel(level == null ? PermissionLevel.READ : level);
        share.setSharedBy(sharer);
        share.setSharedAt(LocalDateTime.now());
        share.setExpiresAt(LocalDateTime.now().plusDays(Math.max(1, expiryDays)));
        share.setActive(true);
        share.setShareToken(UUID.randomUUID().toString().replace("-", ""));
        DocumentShare saved = shareRepository.save(share);

        String shareLink = baseUrl + "/shared/" + saved.getShareToken();
        mailConfig.sendShareNotification(saved.getSharedWithEmail(), document.getTitle(), shareLink, sharer.getName());
        auditService.log(document, sharer, AuditAction.SHARE_EXTERNAL, ip,
                "Shared externally with " + saved.getSharedWithEmail() + " (" + saved.getPermissionLevel() + ", expires in " + expiryDays + "d)");
        return saved;
    }

    @Transactional
    public void revokeShare(Long shareId, User actor, String ip) {
        shareRepository.findById(shareId).ifPresent(share -> {
            share.setActive(false);
            shareRepository.save(share);
            auditService.log(share.getDocument(), actor, AuditAction.REVOKE_SHARE, ip,
                    "Revoked external share for " + share.getSharedWithEmail());
        });
    }
}
