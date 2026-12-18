package com.document.repository;

import com.document.model.DocumentTag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<DocumentTag, Long> {
    Optional<DocumentTag> findByNameIgnoreCase(String name);
    List<DocumentTag> findAllByOrderByNameAsc();
}
