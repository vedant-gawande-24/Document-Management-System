package com.document.config;

import com.document.model.*;
import com.document.repository.*;
import com.document.util.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.time.LocalDateTime;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final TagMappingRepository tagMappingRepository;
    private final DocumentRepository documentRepository;
    private final VersionRepository versionRepository;
    private final PermissionRepository permissionRepository;
    private final AuditRepository auditRepository;
    private final ApprovalRepository approvalRepository;
    private final CommentRepository commentRepository;
    private final PasswordEncoder passwordEncoder;
    private final Path uploadRootPath;

    public DataSeeder(UserRepository userRepository,
                      CategoryRepository categoryRepository,
                      TagRepository tagRepository,
                      TagMappingRepository tagMappingRepository,
                      DocumentRepository documentRepository,
                      VersionRepository versionRepository,
                      PermissionRepository permissionRepository,
                      AuditRepository auditRepository,
                      ApprovalRepository approvalRepository,
                      CommentRepository commentRepository,
                      PasswordEncoder passwordEncoder,
                      Path uploadRootPath) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.tagMappingRepository = tagMappingRepository;
        this.documentRepository = documentRepository;
        this.versionRepository = versionRepository;
        this.permissionRepository = permissionRepository;
        this.auditRepository = auditRepository;
        this.approvalRepository = approvalRepository;
        this.commentRepository = commentRepository;
        this.passwordEncoder = passwordEncoder;
        this.uploadRootPath = uploadRootPath;
    }

    @Override
    public void run(String... args) throws Exception {
        User admin = userRepository.findByEmail("admin@docmanager.local")
                .orElseGet(() -> userRepository.save(new User("admin@docmanager.local", passwordEncoder.encode("admin123"), "Admin User", UserRole.ADMIN)));
        User editor = userRepository.findByEmail("editor@docmanager.local")
                .orElseGet(() -> userRepository.save(new User("editor@docmanager.local", passwordEncoder.encode("editor123"), "Priya Editor", UserRole.EDITOR)));
        User viewer = userRepository.findByEmail("viewer@docmanager.local")
                .orElseGet(() -> userRepository.save(new User("viewer@docmanager.local", passwordEncoder.encode("viewer123"), "Rahul Viewer", UserRole.VIEWER)));

        Category policies = categoryRepository.findByNameIgnoreCase("Policies & Compliance")
                .orElseGet(() -> categoryRepository.save(new Category("Policies & Compliance", "Corporate governance, HR, and security policies", null)));
        Category arch = categoryRepository.findByNameIgnoreCase("Technical Architecture")
                .orElseGet(() -> categoryRepository.save(new Category("Technical Architecture", "System design specs, API contracts, and runbooks", null)));
        categoryRepository.findByNameIgnoreCase("Legal & Contracts")
                .orElseGet(() -> categoryRepository.save(new Category("Legal & Contracts", "Vendor agreements, NDAs, and SLAs", null)));
        categoryRepository.findByNameIgnoreCase("Financial Reports")
                .orElseGet(() -> categoryRepository.save(new Category("Financial Reports", "Quarterly audits, budgets, and invoices", null)));

        DocumentTag tPolicy = tagRepository.findByNameIgnoreCase("policy").orElseGet(() -> tagRepository.save(new DocumentTag("policy")));
        DocumentTag tArch = tagRepository.findByNameIgnoreCase("architecture").orElseGet(() -> tagRepository.save(new DocumentTag("architecture")));
        DocumentTag tComp = tagRepository.findByNameIgnoreCase("compliance").orElseGet(() -> tagRepository.save(new DocumentTag("compliance")));

        if (documentRepository.count() == 0) {
            // Sample Doc 1 with 2 versions (so Version Compare & Rollback work out of the box!)
            String v1Text = "Information Security Policy v1.0\n1. All credentials must be stored in .env files.\n2. Password hashing uses BCrypt.\n";
            String v2Text = "Information Security Policy v2.0\n1. All credentials must be stored in gitignored .env files.\n2. Password hashing uses BCrypt (strength 10).\n3. External shares expire automatically after 7 days.\n";
            String p1 = FileUtils.storeTextSample(uploadRootPath, "security_policy_v1.txt", v1Text);
            String p2 = FileUtils.storeTextSample(uploadRootPath, "security_policy_v2.txt", v2Text);

            Document d1 = new Document();
            d1.setTitle("Enterprise Security & Access Policy");
            d1.setDescription("Mandatory password, .env isolation, and external sharing rules for all teams.");
            d1.setFileName("security_policy_v2.txt");
            d1.setFilePath(p2);
            d1.setFileSize((long) v2Text.length());
            d1.setFileType("text/plain");
            d1.setCategory(policies);
            d1.setUploadedBy(admin);
            d1.setStatus(DocumentStatus.PUBLISHED);
            d1.setVersion(2);
            d1 = documentRepository.save(d1);

            DocumentVersion d1v1 = new DocumentVersion();
            d1v1.setDocument(d1);
            d1v1.setVersionNumber(1);
            d1v1.setFileName("security_policy_v1.txt");
            d1v1.setFilePath(p1);
            d1v1.setFileSize((long) v1Text.length());
            d1v1.setUploadedBy(admin);
            d1v1.setChangeNotes("Initial policy draft");
            d1v1.setCurrent(false);
            versionRepository.save(d1v1);

            DocumentVersion d1v2 = new DocumentVersion();
            d1v2.setDocument(d1);
            d1v2.setVersionNumber(2);
            d1v2.setFileName("security_policy_v2.txt");
            d1v2.setFilePath(p2);
            d1v2.setFileSize((long) v2Text.length());
            d1v2.setUploadedBy(editor);
            d1v2.setChangeNotes("Added 7-day external share expiry mandate");
            d1v2.setCurrent(true);
            versionRepository.save(d1v2);

            tagMappingRepository.save(new DocumentTagMapping(d1, tPolicy));
            tagMappingRepository.save(new DocumentTagMapping(d1, tComp));

            DocumentPermission perm1 = new DocumentPermission();
            perm1.setDocument(d1);
            perm1.setUser(editor);
            perm1.setPermissionLevel(PermissionLevel.WRITE);
            perm1.setGrantedBy(admin);
            permissionRepository.save(perm1);

            DocumentPermission perm2 = new DocumentPermission();
            perm2.setDocument(d1);
            perm2.setUser(viewer);
            perm2.setPermissionLevel(PermissionLevel.READ);
            perm2.setGrantedBy(admin);
            permissionRepository.save(perm2);

            // Sample Doc 2 (Under Review with Pending Approval)
            String archText = "DOCMANAGER Micro-Architecture Spec v1.0\nLayers: Thymeleaf UI -> Spring Security 6 -> Services -> MySQL 8 (12 tables).\n";
            String p3 = FileUtils.storeTextSample(uploadRootPath, "dms_architecture_spec.txt", archText);

            Document d2 = new Document();
            d2.setTitle("DOCMANAGER System Architecture Blueprint");
            d2.setDescription("Layered MVC architecture, version control rollback flow, and MySQL 8 schema reference.");
            d2.setFileName("dms_architecture_spec.txt");
            d2.setFilePath(p3);
            d2.setFileSize((long) archText.length());
            d2.setFileType("text/plain");
            d2.setCategory(arch);
            d2.setUploadedBy(editor);
            d2.setStatus(DocumentStatus.UNDER_REVIEW);
            d2.setVersion(1);
            d2 = documentRepository.save(d2);

            DocumentVersion d2v1 = new DocumentVersion();
            d2v1.setDocument(d2);
            d2v1.setVersionNumber(1);
            d2v1.setFileName("dms_architecture_spec.txt");
            d2v1.setFilePath(p3);
            d2v1.setFileSize((long) archText.length());
            d2v1.setUploadedBy(editor);
            d2v1.setChangeNotes("Initial architecture specification for review");
            d2v1.setCurrent(true);
            versionRepository.save(d2v1);

            tagMappingRepository.save(new DocumentTagMapping(d2, tArch));

            DocumentApproval app = new DocumentApproval();
            app.setDocument(d2);
            app.setRequestedBy(editor);
            app.setStatus(ApprovalStatus.PENDING);
            app.setRequestedAt(LocalDateTime.now());
            app.setComments("Ready for admin sign-off before Q4 release.");
            approvalRepository.save(app);

            DocumentComment comment = new DocumentComment();
            comment.setDocument(d2);
            comment.setUser(viewer);
            comment.setComment("Clear breakdown of the non-destructive rollback version workflow.");
            commentRepository.save(comment);

            AuditTrail a1 = new AuditTrail();
            a1.setDocument(d1);
            a1.setUser(admin);
            a1.setAction(AuditAction.UPLOAD);
            a1.setIpAddress("127.0.0.1");
            a1.setDetails("Seeded Enterprise Security & Access Policy (v2)");
            auditRepository.save(a1);

            AuditTrail a2 = new AuditTrail();
            a2.setDocument(d2);
            a2.setUser(editor);
            a2.setAction(AuditAction.REQUEST_APPROVAL);
            a2.setIpAddress("127.0.0.1");
            a2.setDetails("Submitted DOCMANAGER System Architecture Blueprint for approval");
            auditRepository.save(a2);
        }
    }
}
