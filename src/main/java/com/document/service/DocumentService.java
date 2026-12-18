package com.document.service;

import com.document.dto.DocumentDto;
import com.document.model.Category;
import com.document.model.Document;
import com.document.model.DocumentVersion;
import com.document.model.User;
import com.document.repository.DocumentRepository;
import com.document.repository.VersionRepository;
import com.document.util.AuditAction;
import com.document.util.DocumentStatus;
import com.document.util.FileUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final VersionRepository versionRepository;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final AuditService auditService;
    private final Path uploadRootPath;

    public DocumentService(DocumentRepository documentRepository,
                           VersionRepository versionRepository,
                           CategoryService categoryService,
                           TagService tagService,
                           AuditService auditService,
                           Path uploadRootPath) {
        this.documentRepository = documentRepository;
        this.versionRepository = versionRepository;
        this.categoryService = categoryService;
        this.tagService = tagService;
        this.auditService = auditService;
        this.uploadRootPath = uploadRootPath;
    }

    public List<Document> findAllActive() {
        return documentRepository.findByActiveTrueOrderByUpdatedAtDesc();
    }

    public Document getByIdOrThrow(Long id) {
        return documentRepository.findById(id)
                .filter(Document::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Document not found: " + id));
    }

    @Transactional
    public Document uploadDocument(DocumentDto dto, MultipartFile file, User uploader, String ip) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file to upload.");
        }
        String storedPath = FileUtils.storeFile(uploadRootPath, file);
        String originalName = FileUtils.sanitizeFilename(file.getOriginalFilename());
        String detectedType = FileUtils.detectFileType(originalName, file.getContentType());
        Category category = categoryService.getByIdOrNull(dto.getCategoryId());

        Document doc = new Document();
        doc.setTitle(dto.getTitle().trim());
        doc.setDescription(dto.getDescription());
        doc.setFileName(originalName);
        doc.setFilePath(storedPath);
        doc.setFileSize(file.getSize());
        doc.setFileType(detectedType);
        doc.setCategory(category);
        doc.setUploadedBy(uploader);
        doc.setUploadedAt(LocalDateTime.now());
        doc.setUpdatedAt(LocalDateTime.now());
        doc.setStatus(dto.getStatus() == null ? DocumentStatus.DRAFT : dto.getStatus());
        doc.setVersion(1);
        doc.setActive(true);

        Document saved = documentRepository.save(doc);

        DocumentVersion v1 = new DocumentVersion();
        v1.setDocument(saved);
        v1.setVersionNumber(1);
        v1.setFileName(originalName);
        v1.setFilePath(storedPath);
        v1.setFileSize(file.getSize());
        v1.setUploadedBy(uploader);
        v1.setUploadedAt(LocalDateTime.now());
        v1.setChangeNotes(dto.getChangeNotes() == null || dto.getChangeNotes().isBlank()
                ? "Initial upload (v1)" : dto.getChangeNotes());
        v1.setCurrent(true);
        versionRepository.save(v1);

        tagService.syncDocumentTags(saved, dto.getTags());
        auditService.log(saved, uploader, AuditAction.UPLOAD, ip,
                "Uploaded initial document v1 (" + originalName + ", " + FileUtils.formatFileSize(file.getSize()) + ")");
        return saved;
    }

    @Transactional
    public Document updateMetadata(Long id, DocumentDto dto, User editor, String ip) {
        Document doc = getByIdOrThrow(id);
        doc.setTitle(dto.getTitle().trim());
        doc.setDescription(dto.getDescription());
        doc.setCategory(categoryService.getByIdOrNull(dto.getCategoryId()));
        if (dto.getStatus() != null) {
            doc.setStatus(dto.getStatus());
        }
        doc.setUpdatedAt(LocalDateTime.now());
        Document saved = documentRepository.save(doc);
        tagService.syncDocumentTags(saved, dto.getTags());
        auditService.log(saved, editor, AuditAction.EDIT_METADATA, ip,
                "Updated metadata (status=" + saved.getStatus() + ")");
        return saved;
    }

    @Transactional
    public void softDelete(Long id, User actor, String ip) {
        Document doc = getByIdOrThrow(id);
        doc.setActive(false);
        doc.setStatus(DocumentStatus.ARCHIVED);
        doc.setUpdatedAt(LocalDateTime.now());
        documentRepository.save(doc);
        auditService.log(doc, actor, AuditAction.DELETE, ip, "Archived/deleted document: " + doc.getTitle());
    }
}
