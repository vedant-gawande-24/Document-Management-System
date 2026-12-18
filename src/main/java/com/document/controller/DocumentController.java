package com.document.controller;

import com.document.dto.DocumentDto;
import com.document.model.Document;
import com.document.model.User;
import com.document.service.*;
import com.document.util.AuditAction;
import com.document.util.DocumentStatus;
import com.document.util.FileUtils;
import com.document.util.PermissionLevel;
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

import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
@RequestMapping("/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final VersionService versionService;
    private final PermissionService permissionService;
    private final CommentService commentService;
    private final FavoriteService favoriteService;
    private final ApprovalService approvalService;
    private final ShareService shareService;
    private final AuditService auditService;
    private final UserService userService;

    public DocumentController(DocumentService documentService,
                              CategoryService categoryService,
                              TagService tagService,
                              VersionService versionService,
                              PermissionService permissionService,
                              CommentService commentService,
                              FavoriteService favoriteService,
                              ApprovalService approvalService,
                              ShareService shareService,
                              AuditService auditService,
                              UserService userService) {
        this.documentService = documentService;
        this.categoryService = categoryService;
        this.tagService = tagService;
        this.versionService = versionService;
        this.permissionService = permissionService;
        this.commentService = commentService;
        this.favoriteService = favoriteService;
        this.approvalService = approvalService;
        this.shareService = shareService;
        this.auditService = auditService;
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("documents", documentService.findAllActive());
        model.addAttribute("categories", categoryService.findAllActive());
        model.addAttribute("statuses", DocumentStatus.values());
        model.addAttribute("activeNav", "documents");
        return "documents/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("documentDto", new DocumentDto());
        model.addAttribute("categories", categoryService.findAllActive());
        model.addAttribute("statuses", DocumentStatus.values());
        model.addAttribute("activeNav", "documents");
        return "documents/form";
    }

    @PostMapping("/upload")
    public String upload(@ModelAttribute DocumentDto dto,
                         @RequestParam("file") MultipartFile file,
                         Authentication auth,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        try {
            User uploader = userService.getByEmailOrThrow(auth.getName());
            Document saved = documentService.uploadDocument(dto, file, uploader, request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("success", "Uploaded " + saved.getTitle() + " (v1).");
            return "redirect:/documents/" + saved.getId();
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/documents/new";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Authentication auth, HttpServletRequest request, Model model) {
        Document doc = documentService.getByIdOrThrow(id);
        User user = userService.getByEmailOrThrow(auth.getName());
        auditService.log(doc, user, AuditAction.VIEW, request.getRemoteAddr(), "Viewed document detail (v" + doc.getVersion() + ")");

        model.addAttribute("doc", doc);
        model.addAttribute("tags", tagService.findTagsForDocument(id));
        model.addAttribute("versions", versionService.findVersions(id));
        model.addAttribute("permissions", permissionService.findByDocument(id));
        model.addAttribute("comments", commentService.findByDocument(id));
        model.addAttribute("approvals", approvalService.findByDocument(id));
        model.addAttribute("shares", shareService.findByDocument(id));
        model.addAttribute("auditLogs", auditService.findByDocument(id).stream().limit(10).toList());
        model.addAttribute("isFavorite", favoriteService.isFavorite(user.getId(), id));
        model.addAttribute("canWrite", permissionService.hasPermission(doc, user, PermissionLevel.WRITE));
        model.addAttribute("canAdmin", permissionService.hasPermission(doc, user, PermissionLevel.ADMIN));
        model.addAttribute("allUsers", userService.findAll());
        model.addAttribute("permissionLevels", PermissionLevel.values());
        model.addAttribute("isTextPreview", FileUtils.isTextPreviewable(doc.getFileType(), doc.getFileName()));
        model.addAttribute("previewContent", FileUtils.isTextPreviewable(doc.getFileType(), doc.getFileName())
                ? FileUtils.readPreviewText(doc.getFilePath(), 4000) : null);
        model.addAttribute("checksum", FileUtils.sha256Short(doc.getFilePath()));
        model.addAttribute("activeNav", "documents");
        return "documents/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Document doc = documentService.getByIdOrThrow(id);
        DocumentDto dto = new DocumentDto();
        dto.setTitle(doc.getTitle());
        dto.setDescription(doc.getDescription());
        dto.setCategoryId(doc.getCategory() != null ? doc.getCategory().getId() : null);
        dto.setStatus(doc.getStatus());
        dto.setTags(tagService.getCommaSeparatedTags(id));

        model.addAttribute("doc", doc);
        model.addAttribute("documentDto", dto);
        model.addAttribute("categories", categoryService.findAllActive());
        model.addAttribute("statuses", DocumentStatus.values());
        model.addAttribute("activeNav", "documents");
        return "documents/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @ModelAttribute DocumentDto dto,
                         Authentication auth,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        User editor = userService.getByEmailOrThrow(auth.getName());
        documentService.updateMetadata(id, dto, editor, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("success", "Document metadata updated.");
        return "redirect:/documents/" + id;
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id, Authentication auth, HttpServletRequest request) {
        Document doc = documentService.getByIdOrThrow(id);
        User user = userService.getByEmailOrThrow(auth.getName());
        auditService.log(doc, user, AuditAction.DOWNLOAD, request.getRemoteAddr(), "Downloaded v" + doc.getVersion() + " (" + doc.getFileName() + ")");

        Path filePath = Paths.get(doc.getFilePath());
        Resource resource = new FileSystemResource(filePath);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(doc.getFileType()))
                .body(resource);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Authentication auth, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        User actor = userService.getByEmailOrThrow(auth.getName());
        documentService.softDelete(id, actor, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("success", "Document archived and removed from active list.");
        return "redirect:/documents";
    }
}
