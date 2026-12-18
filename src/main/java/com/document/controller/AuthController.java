package com.document.controller;

import com.document.service.AuditService;
import com.document.service.DocumentService;
import com.document.service.ReportService;
import com.document.service.UserService;
import com.document.util.UserRole;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;
    private final ReportService reportService;
    private final DocumentService documentService;
    private final AuditService auditService;

    public AuthController(UserService userService,
                          ReportService reportService,
                          DocumentService documentService,
                          AuditService auditService) {
        this.userService = userService;
        this.reportService = reportService;
        this.documentService = documentService;
        this.auditService = auditService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String handleRegister(@RequestParam String name,
                                 @RequestParam String email,
                                 @RequestParam String password,
                                 @RequestParam(defaultValue = "VIEWER") UserRole role,
                                 RedirectAttributes redirectAttributes) {
        try {
            UserRole safeRole = (role == UserRole.ADMIN) ? UserRole.VIEWER : role;
            userService.register(name, email, password, safeRole);
            redirectAttributes.addFlashAttribute("success", "Registration successful. Please sign in.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", reportService.getDashboardStats());
        model.addAttribute("recentDocuments", documentService.findAllActive().stream().limit(6).toList());
        model.addAttribute("recentAudit", auditService.findRecent().stream().limit(8).toList());
        model.addAttribute("activeNav", "dashboard");
        return "dashboard";
    }
}
