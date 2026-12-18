package com.document.controller;

import com.document.model.Document;
import com.document.model.User;
import com.document.service.ApprovalService;
import com.document.service.DocumentService;
import com.document.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/approvals")
public class ApprovalController {

    private final ApprovalService approvalService;
    private final DocumentService documentService;
    private final UserService userService;

    public ApprovalController(ApprovalService approvalService, DocumentService documentService, UserService userService) {
        this.approvalService = approvalService;
        this.documentService = documentService;
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("approvals", approvalService.findAll());
        model.addAttribute("activeNav", "approvals");
        return "approvals/list";
    }

    @PostMapping("/request/{documentId}")
    public String request(@PathVariable Long documentId,
                          @RequestParam(required = false) String comments,
                          Authentication auth,
                          HttpServletRequest request,
                          RedirectAttributes redirectAttributes) {
        Document doc = documentService.getByIdOrThrow(documentId);
        User requester = userService.getByEmailOrThrow(auth.getName());
        approvalService.requestApproval(doc, requester, comments, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("success", "Approval requested. Document status set to Under Review.");
        return "redirect:/documents/" + documentId;
    }

    @PostMapping("/{approvalId}/decide")
    public String decide(@PathVariable Long approvalId,
                         @RequestParam boolean approve,
                         @RequestParam(required = false) String comments,
                         Authentication auth,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        User approver = userService.getByEmailOrThrow(auth.getName());
        approvalService.decide(approvalId, approve, comments, approver, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("success", approve ? "Document approved." : "Document returned to Draft.");
        return "redirect:/approvals";
    }
}
