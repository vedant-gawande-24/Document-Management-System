package com.document.controller;

import com.document.model.Document;
import com.document.model.User;
import com.document.service.DocumentService;
import com.document.service.PermissionService;
import com.document.service.UserService;
import com.document.util.PermissionLevel;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/permissions")
public class PermissionController {

    private final PermissionService permissionService;
    private final DocumentService documentService;
    private final UserService userService;

    public PermissionController(PermissionService permissionService, DocumentService documentService, UserService userService) {
        this.permissionService = permissionService;
        this.documentService = documentService;
        this.userService = userService;
    }

    @GetMapping("/{documentId}")
    public String manage(@PathVariable Long documentId, Model model) {
        Document doc = documentService.getByIdOrThrow(documentId);
        model.addAttribute("doc", doc);
        model.addAttribute("permissions", permissionService.findByDocument(documentId));
        model.addAttribute("users", userService.findAll());
        model.addAttribute("levels", PermissionLevel.values());
        model.addAttribute("activeNav", "documents");
        return "permissions/list";
    }

    @PostMapping("/{documentId}/grant")
    public String grant(@PathVariable Long documentId,
                        @RequestParam Long userId,
                        @RequestParam PermissionLevel permissionLevel,
                        Authentication auth,
                        HttpServletRequest request,
                        RedirectAttributes redirectAttributes) {
        Document doc = documentService.getByIdOrThrow(documentId);
        User target = userService.getByIdOrThrow(userId);
        User granter = userService.getByEmailOrThrow(auth.getName());
        permissionService.grantPermission(doc, target, permissionLevel, granter, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("success", "Granted " + permissionLevel + " to " + target.getEmail());
        return "redirect:/documents/" + documentId;
    }

    @PostMapping("/{documentId}/revoke/{permissionId}")
    public String revoke(@PathVariable Long documentId,
                         @PathVariable Long permissionId,
                         Authentication auth,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        User actor = userService.getByEmailOrThrow(auth.getName());
        permissionService.revokePermission(permissionId, actor, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("success", "Permission revoked.");
        return "redirect:/documents/" + documentId;
    }
}
