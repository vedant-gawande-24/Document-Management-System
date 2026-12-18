package com.document;

import com.document.dto.DocumentDto;
import com.document.model.Document;
import com.document.model.User;
import com.document.service.DocumentService;
import com.document.service.UserService;
import com.document.util.DocumentStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class DocumentServiceTest {

    @Autowired private DocumentService documentService;
    @Autowired private UserService userService;

    @Test
    void uploadsDocumentAndCreatesInitialVersion() throws Exception {
        User admin = userService.getByEmailOrThrow("admin@docmanager.local");
        DocumentDto dto = new DocumentDto();
        dto.setTitle("Q4 Compliance Checklist");
        dto.setDescription("Audit checklist");
        dto.setStatus(DocumentStatus.DRAFT);
        dto.setTags("compliance, q4");

        MockMultipartFile file = new MockMultipartFile("file", "checklist.txt", "text/plain", "Check 1".getBytes());
        Document saved = documentService.uploadDocument(dto, file, admin, "127.0.0.1");

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getVersion()).isEqualTo(1);
        assertThat(saved.getFileName()).isEqualTo("checklist.txt");
    }
}
