package com.document.controller;

import com.document.model.Document;
import com.document.model.DocumentShare;
import com.document.model.User;
import com.document.service.DocumentService;
import com.document.service.ShareService;
import com.document.service.UserService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Paths;
import java.util.Optional;

@Controller
public class ShareController {

    private final ShareService shareService;
    private final DocumentService documentService;
    private final UserService userService;

    public ShareController(ShareService shareService, DocumentService documentService, UserService userService) {
        this.shareService = shareService;
        this.documentService = documentService;
        this.userService = userService;
    }

    @GetMapping("/shares")
    public String listShares(Model model) {
        model.addAttribute("shares", shareService.findAll());
        model.addAttribute("activeNav", "shares");
        return "shares/list";
    }

    @PostMapping("/shares/{documentId}/create")
    public String createShare(@PathVariable Long documentId,
                              @RequestParam String email,
                              @RequestParam(defaultValue = "READ") PermissionLevel permissionLevel,
                              @RequestParam(defaultValue = "7") int expiryDays,
                              Authentication auth,
                              HttpServletRequest request,
                              RedirectAttributes redirectAttributes) {
        Document doc = documentService.getByIdOrThrow(documentId);
        User sharer = userService.getByEmailOrThrow(auth.getName());
        String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
        DocumentShare share = shareService.shareExternal(doc, email, permissionLevel, expiryDays, sharer, baseUrl, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("success", "Shared with " + email + " — link: /shared/" + share.getShareToken());
        return "redirect:/documents/" + documentId;
    }

    @PostMapping("/shares/{shareId}/revoke")
    public String revoke(@PathVariable Long shareId,
                         @RequestParam(required = false) Long documentId,
                         Authentication auth,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        User actor = userService.getByEmailOrThrow(auth.getName());
        shareService.revokeShare(shareId, actor, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("success", "External share revoked.");
        return documentId != null ? "redirect:/documents/" + documentId : "redirect:/shares";
    }

    @GetMapping("/shared/{token}")
    public String viewPublicShare(@PathVariable String token, Model model) {
        Optional<DocumentShare> valid = shareService.findValidByToken(token);
        if (valid.isEmpty()) {
            model.addAttribute("expired", true);
            return "shares/public";
        }
        DocumentShare share = valid.get();
        Document doc = share.getDocument();
        model.addAttribute("expired", false);
        model.addAttribute("share", share);
        model.addAttribute("doc", doc);
        model.addAttribute("isTextPreview", FileUtils.isTextPreviewable(doc.getFileType(), doc.getFileName()));
        model.addAttribute("previewContent", FileUtils.isTextPreviewable(doc.getFileType(), doc.getFileName())
                ? FileUtils.readPreviewText(doc.getFilePath(), 4000) : null);
        return "shares/public";
    }

    @GetMapping("/shared/{token}/download")
    public ResponseEntity<Resource> downloadPublicShare(@PathVariable String token) {
        DocumentShare share = shareService.findValidByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Share link expired or invalid."));
        Document doc = share.getDocument();
        Resource res = new FileSystemResource(Paths.get(doc.getFilePath()));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(doc.getFileType()))
                .body(res);
    }
}
