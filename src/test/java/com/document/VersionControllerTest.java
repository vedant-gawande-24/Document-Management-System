package com.document;

import com.document.service.DocumentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class VersionControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private DocumentService documentService;

    @Test
    @WithMockUser(username = "admin@docmanager.local", roles = "ADMIN")
    void versionHistoryPageLoads() throws Exception {
        Long docId = documentService.findAllActive().get(0).getId();
        mockMvc.perform(get("/versions/" + docId)).andExpect(status().isOk());
    }
}
