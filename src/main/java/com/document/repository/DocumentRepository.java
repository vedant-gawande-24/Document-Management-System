package com.document.repository;

import com.document.model.Document;
import com.document.util.DocumentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByActiveTrueOrderByUpdatedAtDesc();
    long countByActiveTrue();
    long countByActiveTrueAndStatus(DocumentStatus status);

    @Query("SELECT COALESCE(SUM(d.fileSize), 0) FROM Document d WHERE d.active = true")
    long sumActiveFileSize();

    @Query("SELECT d FROM Document d WHERE d.active = true " +
           "AND (:keyword IS NULL OR LOWER(d.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(COALESCE(d.description, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(d.fileName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:categoryId IS NULL OR d.category.id = :categoryId) " +
           "AND (:status IS NULL OR d.status = :status) " +
           "ORDER BY d.updatedAt DESC")
    List<Document> searchDocuments(@Param("keyword") String keyword,
                                   @Param("categoryId") Long categoryId,
                                   @Param("status") DocumentStatus status);
}
