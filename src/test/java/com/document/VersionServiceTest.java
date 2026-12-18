package com.document;

import com.document.dto.DocumentDto;
import com.document.model.Document;
import com.document.model.DocumentVersion;
import com.document.model.User;
import com.document.service.DocumentService;
import com.document.service.UserService;
import com.document.service.VersionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class VersionServiceTest {

    @Autowired private DocumentService documentService;
    @Autowired private VersionService versionService;
    @Autowired private UserService userService;

    @Test
    void incrementsVersionAndSupportsNonDestructiveRollback() throws Exception {
        User admin = userService.getByEmailOrThrow("admin@docmanager.local");
        DocumentDto dto = new DocumentDto();
        dto.setTitle("Rollback Test Spec");
        Document doc = documentService.uploadDocument(
                dto, new MockMultipartFile("file", "spec_v1.txt", "text/plain", "Version 1".getBytes()), admin, "127.0.0.1");

        DocumentVersion v2 = versionService.uploadNewVersion(
                doc, new MockMultipartFile("file", "spec_v2.txt", "text/plain", "Version 2".getBytes()), "Added section 2", admin, "127.0.0.1");
        assertThat(v2.getVersionNumber()).isEqualTo(2);

        DocumentVersion v3 = versionService.rollbackToVersion(doc, 1, admin, "127.0.0.1");
        assertThat(v3.getVersionNumber()).isEqualTo(3);
        assertThat(v3.getFileName()).isEqualTo("spec_v1.txt");
        assertThat(versionService.findVersions(doc.getId())).hasSize(3);
    }
}
