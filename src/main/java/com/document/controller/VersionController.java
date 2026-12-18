package com.document.controller;

import com.document.model.Document;
import com.document.model.DocumentVersion;
import com.document.model.User;
import com.document.service.DocumentService;
import com.document.service.UserService;
import com.document.service.VersionService;
import com.document.util.FileUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Paths;
import java.util.List;

@Controller
@RequestMapping("/versions")
public class VersionController {

    private final VersionService versionService;
    private final DocumentService documentService;
    private final UserService userService;

    public VersionController(VersionService versionService, DocumentService documentService, UserService userService) {
        this.versionService = versionService;
        this.documentService = documentService;
        this.userService = userService;
    }

    @GetMapping("/{documentId}")
    public String history(@PathVariable Long documentId, Model model) {
        Document doc = documentService.getByIdOrThrow(documentId);
        List<DocumentVersion> versions = versionService.findVersions(documentId);
        model.addAttribute("doc", doc);
        model.addAttribute("versions", versions);
        model.addAttribute("activeNav", "documents");
        return "versions/history";
    }

    @PostMapping("/{documentId}/upload")
    public String uploadNewVersion(@PathVariable Long documentId,
                                   @RequestParam("file") MultipartFile file,
                                   @RequestParam(required = false) String changeNotes,
                                   Authentication auth,
                                   HttpServletRequest request,
                                   RedirectAttributes redirectAttributes) {
        try {
            Document doc = documentService.getByIdOrThrow(documentId);
            User uploader = userService.getByEmailOrThrow(auth.getName());
            DocumentVersion v = versionService.uploadNewVersion(doc, file, changeNotes, uploader, request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("success", "Uploaded version v" + v.getVersionNumber() + ".");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/versions/" + documentId;
    }

    @PostMapping("/{documentId}/rollback/{versionNumber}")
    public String rollback(@PathVariable Long documentId,
                           @PathVariable Integer versionNumber,
                           Authentication auth,
                           HttpServletRequest request,
                           RedirectAttributes redirectAttributes) {
        Document doc = documentService.getByIdOrThrow(documentId);
        User actor = userService.getByEmailOrThrow(auth.getName());
        DocumentVersion restored = versionService.rollbackToVersion(doc, versionNumber, actor, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("success",
                "Rolled back to v" + versionNumber + " (recorded as new current v" + restored.getVersionNumber() + ").");
        return "redirect:/versions/" + documentId;
    }

    @GetMapping("/{documentId}/compare")
    public String compare(@PathVariable Long documentId,
                          @RequestParam Integer v1,
                          @RequestParam Integer v2,
                          Model model) {
        Document doc = documentService.getByIdOrThrow(documentId);
        DocumentVersion ver1 = versionService.getVersionOrThrow(documentId, v1);
        DocumentVersion ver2 = versionService.getVersionOrThrow(documentId, v2);
        model.addAttribute("doc", doc);
        model.addAttribute("ver1", ver1);
        model.addAttribute("ver2", ver2);
        model.addAttribute("text1", FileUtils.readPreviewText(ver1.getFilePath(), 6000));
        model.addAttribute("text2", FileUtils.readPreviewText(ver2.getFilePath(), 6000));
        model.addAttribute("hash1", FileUtils.sha256Short(ver1.getFilePath()));
        model.addAttribute("hash2", FileUtils.sha256Short(ver2.getFilePath()));
        model.addAttribute("activeNav", "documents");
        return "versions/compare";
    }

    @GetMapping("/{documentId}/download/{versionNumber}")
    public ResponseEntity<Resource> downloadVersion(@PathVariable Long documentId, @PathVariable Integer versionNumber) {
        DocumentVersion ver = versionService.getVersionOrThrow(documentId, versionNumber);
        Resource res = new FileSystemResource(Paths.get(ver.getFilePath()));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + ver.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(res);
    }
}
