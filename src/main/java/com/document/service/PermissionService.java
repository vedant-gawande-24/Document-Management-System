package com.document.service;

import com.document.model.Document;
import com.document.model.DocumentPermission;
import com.document.model.User;
import com.document.repository.PermissionRepository;
import com.document.util.AuditAction;
import com.document.util.PermissionLevel;
import com.document.util.UserRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final AuditService auditService;

    public PermissionService(PermissionRepository permissionRepository, AuditService auditService) {
        this.permissionRepository = permissionRepository;
        this.auditService = auditService;
    }

    public List<DocumentPermission> findByDocument(Long documentId) {
        return permissionRepository.findByDocumentIdOrderByGrantedAtDesc(documentId);
    }

    public PermissionLevel resolveEffectivePermission(Document document, User user) {
        if (user == null || document == null) return null;
        if (user.getRole() == UserRole.ADMIN) return PermissionLevel.ADMIN;
        if (document.getUploadedBy() != null && document.getUploadedBy().getId().equals(user.getId())) {
            return PermissionLevel.ADMIN;
        }
        Optional<DocumentPermission> explicit = permissionRepository.findByDocumentIdAndUserId(document.getId(), user.getId());
        if (explicit.isPresent()) {
            return explicit.get().getPermissionLevel();
        }
        return user.getRole() == UserRole.EDITOR ? PermissionLevel.WRITE : PermissionLevel.READ;
    }

    public boolean hasPermission(Document document, User user, PermissionLevel required) {
        PermissionLevel effective = resolveEffectivePermission(document, user);
        return effective != null && effective.satisfies(required);
    }

    @Transactional
    public DocumentPermission grantPermission(Document document, User targetUser, PermissionLevel level, User granter, String ip) {
        DocumentPermission perm = permissionRepository.findByDocumentIdAndUserId(document.getId(), targetUser.getId())
                .orElse(new DocumentPermission());
        perm.setDocument(document);
        perm.setUser(targetUser);
        perm.setPermissionLevel(level);
        perm.setGrantedBy(granter);
        perm.setGrantedAt(LocalDateTime.now());
        DocumentPermission saved = permissionRepository.save(perm);

        auditService.log(document, granter, AuditAction.GRANT_PERMISSION, ip,
                "Granted " + level + " permission to " + targetUser.getEmail());
        return saved;
    }

    @Transactional
    public void revokePermission(Long permissionId, User actor, String ip) {
        permissionRepository.findById(permissionId).ifPresent(perm -> {
            Document doc = perm.getDocument();
            String targetEmail = perm.getUser().getEmail();
            permissionRepository.delete(perm);
            auditService.log(doc, actor, AuditAction.REVOKE_PERMISSION, ip,
                    "Revoked " + perm.getPermissionLevel() + " permission from " + targetEmail);
        });
    }
}
