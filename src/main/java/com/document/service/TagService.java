package com.document.service;

import com.document.model.Document;
import com.document.model.DocumentTag;
import com.document.model.DocumentTagMapping;
import com.document.repository.TagMappingRepository;
import com.document.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final TagMappingRepository tagMappingRepository;

    public TagService(TagRepository tagRepository, TagMappingRepository tagMappingRepository) {
        this.tagRepository = tagRepository;
        this.tagMappingRepository = tagMappingRepository;
    }

    public List<DocumentTag> findAll() {
        return tagRepository.findAllByOrderByNameAsc();
    }

    public List<DocumentTag> findTagsForDocument(Long documentId) {
        return tagMappingRepository.findByDocumentId(documentId)
                .stream()
                .map(DocumentTagMapping::getTag)
                .collect(Collectors.toList());
    }

    public String getCommaSeparatedTags(Long documentId) {
        return findTagsForDocument(documentId)
                .stream()
                .map(DocumentTag::getName)
                .collect(Collectors.joining(", "));
    }

    @Transactional
    public DocumentTag createIfAbsent(String rawName) {
        String normalized = rawName.trim().toLowerCase();
        return tagRepository.findByNameIgnoreCase(normalized)
                .orElseGet(() -> tagRepository.save(new DocumentTag(normalized)));
    }

    @Transactional
    public void syncDocumentTags(Document document, String commaSeparatedTags) {
        tagMappingRepository.deleteByDocumentId(document.getId());
        if (commaSeparatedTags == null || commaSeparatedTags.isBlank()) {
            return;
        }
        Arrays.stream(commaSeparatedTags.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .distinct()
                .forEach(tagName -> {
                    DocumentTag tag = createIfAbsent(tagName);
                    tagMappingRepository.save(new DocumentTagMapping(document, tag));
                });
    }

    @Transactional
    public void deleteTag(Long id) {
        tagRepository.deleteById(id);
    }
}
