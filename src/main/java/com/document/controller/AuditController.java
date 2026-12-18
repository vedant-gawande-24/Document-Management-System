package com.document.controller;

import com.document.model.AuditTrail;
import com.document.service.AuditService;
import com.document.service.ReportService;
import com.document.util.AuditAction;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/audit")
public class AuditController {

    private final AuditService auditService;
    private final ReportService reportService;

    public AuditController(AuditService auditService, ReportService reportService) {
        this.auditService = auditService;
        this.reportService = reportService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) AuditAction action, Model model) {
        List<AuditTrail> logs = (action != null) ? auditService.findByAction(action) : auditService.findRecent();
        model.addAttribute("logs", logs);
        model.addAttribute("selectedAction", action);
        model.addAttribute("actions", AuditAction.values());
        model.addAttribute("activeNav", "audit");
        return "audit/list";
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf() throws Exception {
        byte[] pdf = reportService.exportAuditPdf(auditService.findRecent());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"docmanager_audit_trail.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
