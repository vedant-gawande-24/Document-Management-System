package com.document;

import com.document.model.Document;
import com.document.model.User;
import com.document.service.DocumentService;
import com.document.service.PermissionService;
import com.document.service.UserService;
import com.document.util.PermissionLevel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class PermissionServiceTest {

    @Autowired private PermissionService permissionService;
    @Autowired private DocumentService documentService;
    @Autowired private UserService userService;

    @Test
    void grantsExplicitWritePermissionToViewer() {
        User admin = userService.getByEmailOrThrow("admin@docmanager.local");
        User viewer = userService.getByEmailOrThrow("viewer@docmanager.local");
        Document doc = documentService.findAllActive().get(0);

        permissionService.grantPermission(doc, viewer, PermissionLevel.WRITE, admin, "127.0.0.1");
        assertThat(permissionService.hasPermission(doc, viewer, PermissionLevel.WRITE)).isTrue();
    }
}
