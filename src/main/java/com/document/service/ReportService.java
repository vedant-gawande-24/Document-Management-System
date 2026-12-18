package com.document.service;

import com.document.model.AuditTrail;
import com.document.repository.ApprovalRepository;
import com.document.repository.DocumentRepository;
import com.document.repository.ShareRepository;
import com.document.repository.UserRepository;
import com.document.util.ApprovalStatus;
import com.document.util.DocumentStatus;
import com.document.util.FileUtils;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final ApprovalRepository approvalRepository;
    private final ShareRepository shareRepository;

    public ReportService(DocumentRepository documentRepository,
                         UserRepository userRepository,
                         ApprovalRepository approvalRepository,
                         ShareRepository shareRepository) {
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.approvalRepository = approvalRepository;
        this.shareRepository = shareRepository;
    }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalDocuments", documentRepository.countByActiveTrue());
        stats.put("publishedCount", documentRepository.countByActiveTrueAndStatus(DocumentStatus.PUBLISHED));
        stats.put("draftCount", documentRepository.countByActiveTrueAndStatus(DocumentStatus.DRAFT));
        stats.put("underReviewCount", documentRepository.countByActiveTrueAndStatus(DocumentStatus.UNDER_REVIEW));
        stats.put("approvedCount", documentRepository.countByActiveTrueAndStatus(DocumentStatus.APPROVED));
        stats.put("storageUsed", FileUtils.formatFileSize(documentRepository.sumActiveFileSize()));
        stats.put("totalUsers", userRepository.count());
        stats.put("pendingApprovals", approvalRepository.findByStatusOrderByRequestedAtDesc(ApprovalStatus.PENDING).size());
        stats.put("activeShares", shareRepository.findAllByOrderBySharedAtDesc().stream().filter(s -> s.isActive() && !s.isExpired()).count());
        return stats;
    }

    public byte[] exportAuditPdf(List<AuditTrail> entries) throws DocumentException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        com.itextpdf.text.Document pdf = new com.itextpdf.text.Document(PageSize.A4.rotate(), 32, 32, 36, 36);
        PdfWriter.getInstance(pdf, out);
        pdf.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.DARK_GRAY);
        Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.GRAY);
        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, BaseColor.WHITE);
        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9, BaseColor.BLACK);

        pdf.add(new Paragraph("DOCMANAGER — Enterprise Audit Trail Report", titleFont));
        pdf.add(new Paragraph("Task JV-EN-005 | Generated automatically via iText PDF", subFont));
        pdf.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(new float[]{1.8f, 1.5f, 2.0f, 1.8f, 1.2f, 3.2f});
        table.setWidthPercentage(100);

        String[] headers = {"Timestamp", "Action", "Document", "User", "IP Address", "Details"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
            cell.setBackgroundColor(new BaseColor(30, 58, 138));
            cell.setPadding(6);
            table.addCell(cell);
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (AuditTrail a : entries) {
            table.addCell(new Phrase(a.getTimestamp() != null ? a.getTimestamp().format(fmt) : "-", cellFont));
            table.addCell(new Phrase(a.getAction() != null ? a.getAction().name() : "-", cellFont));
            table.addCell(new Phrase(a.getDocument() != null ? a.getDocument().getTitle() : "System", cellFont));
            table.addCell(new Phrase(a.getUser() != null ? a.getUser().getEmail() : "System", cellFont));
            table.addCell(new Phrase(a.getIpAddress() != null ? a.getIpAddress() : "-", cellFont));
            table.addCell(new Phrase(a.getDetails() != null ? a.getDetails() : "-", cellFont));
        }

        pdf.add(table);
        pdf.close();
        return out.toByteArray();
    }
}
