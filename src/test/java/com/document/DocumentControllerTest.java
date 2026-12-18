package com.document;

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
class DocumentControllerTest {

    @Autowired private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "admin@docmanager.local", roles = "ADMIN")
    void documentsPageLoadsForAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/documents")).andExpect(status().isOk());
    }
}
