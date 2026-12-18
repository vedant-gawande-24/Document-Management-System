package com.document.service;

import com.document.dto.SearchDto;
import com.document.model.Document;
import com.document.model.DocumentTagMapping;
import com.document.repository.DocumentRepository;
import com.document.repository.TagMappingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SearchService {

    private final DocumentRepository documentRepository;
    private final TagMappingRepository tagMappingRepository;

    public SearchService(DocumentRepository documentRepository, TagMappingRepository tagMappingRepository) {
        this.documentRepository = documentRepository;
        this.tagMappingRepository = tagMappingRepository;
    }

    public List<Document> search(SearchDto criteria) {
        String kw = (criteria.getKeyword() == null || criteria.getKeyword().isBlank())
                ? null : criteria.getKeyword().trim();
        List<Document> results = documentRepository.searchDocuments(kw, criteria.getCategoryId(), criteria.getStatus());

        if (criteria.getTag() != null && !criteria.getTag().isBlank()) {
            Set<Long> taggedDocIds = tagMappingRepository.findByTagNameIgnoreCase(criteria.getTag().trim())
                    .stream()
                    .map(DocumentTagMapping::getDocument)
                    .map(Document::getId)
                    .collect(Collectors.toSet());
            results = results.stream()
                    .filter(d -> taggedDocIds.contains(d.getId()))
                    .collect(Collectors.toList());
        }
        return results;
    }
}
