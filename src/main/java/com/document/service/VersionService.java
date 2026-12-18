package com.document.service;

import com.document.model.Document;
import com.document.model.DocumentVersion;
import com.document.model.User;
import com.document.repository.DocumentRepository;
import com.document.repository.VersionRepository;
import com.document.util.AuditAction;
import com.document.util.FileUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VersionService {

    private final VersionRepository versionRepository;
    private final DocumentRepository documentRepository;
    private final AuditService auditService;
    private final Path uploadRootPath;

    public VersionService(VersionRepository versionRepository,
                          DocumentRepository documentRepository,
                          AuditService auditService,
                          Path uploadRootPath) {
        this.versionRepository = versionRepository;
        this.documentRepository = documentRepository;
        this.auditService = auditService;
        this.uploadRootPath = uploadRootPath;
    }

    public List<DocumentVersion> findVersions(Long documentId) {
        return versionRepository.findByDocumentIdOrderByVersionNumberDesc(documentId);
    }

    public DocumentVersion getVersionOrThrow(Long documentId, Integer versionNumber) {
        return versionRepository.findByDocumentIdAndVersionNumber(documentId, versionNumber)
                .orElseThrow(() -> new IllegalArgumentException("Version v" + versionNumber + " not found"));
    }

    @Transactional
    public DocumentVersion uploadNewVersion(Document document, MultipartFile file, String changeNotes, User uploader, String ip) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please choose a file for the new version.");
        }
        List<DocumentVersion> existing = versionRepository.findByDocumentIdOrderByVersionNumberDesc(document.getId());
        int nextVersion = existing.isEmpty() ? document.getVersion() + 1 : existing.get(0).getVersionNumber() + 1;

        for (DocumentVersion v : existing) {
            if (v.isCurrent()) {
                v.setCurrent(false);
                versionRepository.save(v);
            }
        }

        String storedPath = FileUtils.storeFile(uploadRootPath, file);
        String originalName = FileUtils.sanitizeFilename(file.getOriginalFilename());
        String detectedType = FileUtils.detectFileType(originalName, file.getContentType());

        DocumentVersion newVer = new DocumentVersion();
        newVer.setDocument(document);
        newVer.setVersionNumber(nextVersion);
        newVer.setFileName(originalName);
        newVer.setFilePath(storedPath);
        newVer.setFileSize(file.getSize());
        newVer.setUploadedBy(uploader);
        newVer.setUploadedAt(LocalDateTime.now());
        newVer.setChangeNotes(changeNotes == null || changeNotes.isBlank()
                ? "Uploaded version v" + nextVersion : changeNotes.trim());
        newVer.setCurrent(true);
        DocumentVersion savedVer = versionRepository.save(newVer);

        document.setFileName(originalName);
        document.setFilePath(storedPath);
        document.setFileSize(file.getSize());
        document.setFileType(detectedType);
        document.setVersion(nextVersion);
        document.setUpdatedAt(LocalDateTime.now());
        documentRepository.save(document);

        auditService.log(document, uploader, AuditAction.NEW_VERSION, ip,
                "Uploaded v" + nextVersion + " (" + originalName + "): " + newVer.getChangeNotes());
        return savedVer;
    }

    @Transactional
    public DocumentVersion rollbackToVersion(Document document, Integer targetVersionNumber, User actor, String ip) {
        DocumentVersion target = getVersionOrThrow(document.getId(), targetVersionNumber);
        List<DocumentVersion> existing = versionRepository.findByDocumentIdOrderByVersionNumberDesc(document.getId());
        int nextVersion = existing.isEmpty() ? document.getVersion() + 1 : existing.get(0).getVersionNumber() + 1;

        for (DocumentVersion v : existing) {
            if (v.isCurrent()) {
                v.setCurrent(false);
                versionRepository.save(v);
            }
        }

        // Preserve non-destructive version history by recording rollback as a new current version
        DocumentVersion restored = new DocumentVersion();
        restored.setDocument(document);
        restored.setVersionNumber(nextVersion);
        restored.setFileName(target.getFileName());
        restored.setFilePath(target.getFilePath());
        restored.setFileSize(target.getFileSize());
        restored.setUploadedBy(actor);
        restored.setUploadedAt(LocalDateTime.now());
        restored.setChangeNotes("Rolled back to v" + targetVersionNumber + " (" + target.getFileName() + ")");
        restored.setCurrent(true);
        DocumentVersion saved = versionRepository.save(restored);

        document.setFileName(target.getFileName());
        document.setFilePath(target.getFilePath());
        document.setFileSize(target.getFileSize());
        document.setVersion(nextVersion);
        document.setUpdatedAt(LocalDateTime.now());
        documentRepository.save(document);

        auditService.log(document, actor, AuditAction.ROLLBACK_VERSION, ip,
                "Rolled back document from v" + (nextVersion - 1) + " to v" + targetVersionNumber + " (saved as v" + nextVersion + ")");
        return saved;
    }
}
