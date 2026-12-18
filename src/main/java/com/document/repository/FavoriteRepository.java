package com.document.repository;

import com.document.model.DocumentFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<DocumentFavorite, Long> {
    List<DocumentFavorite> findByUserIdOrderByAddedAtDesc(Long userId);
    Optional<DocumentFavorite> findByUserIdAndDocumentId(Long userId, Long documentId);
    boolean existsByUserIdAndDocumentId(Long userId, Long documentId);
}
