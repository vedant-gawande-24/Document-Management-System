package com.document.service;

import com.document.model.Document;
import com.document.model.DocumentFavorite;
import com.document.model.User;
import com.document.repository.FavoriteRepository;
import com.document.util.AuditAction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final AuditService auditService;

    public FavoriteService(FavoriteRepository favoriteRepository, AuditService auditService) {
        this.favoriteRepository = favoriteRepository;
        this.auditService = auditService;
    }

    public List<DocumentFavorite> findByUser(Long userId) {
        return favoriteRepository.findByUserIdOrderByAddedAtDesc(userId);
    }

    public boolean isFavorite(Long userId, Long documentId) {
        return favoriteRepository.existsByUserIdAndDocumentId(userId, documentId);
    }

    @Transactional
    public boolean toggle(User user, Document document, String ip) {
        Optional<DocumentFavorite> existing = favoriteRepository.findByUserIdAndDocumentId(user.getId(), document.getId());
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            auditService.log(document, user, AuditAction.FAVORITE_TOGGLE, ip, "Removed from favorites");
            return false;
        }
        favoriteRepository.save(new DocumentFavorite(user, document));
        auditService.log(document, user, AuditAction.FAVORITE_TOGGLE, ip, "Added to favorites");
        return true;
    }
}
