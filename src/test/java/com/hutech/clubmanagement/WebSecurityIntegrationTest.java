package com.hutech.clubmanagement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class WebSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicHomeAndClubs_ReturnOk() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("HUTECH")));

        mockMvc.perform(get("/clubs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("HUTECH-IT")));

        mockMvc.perform(get("/clubs/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("HUTECH-IT")));

        mockMvc.perform(get("/events"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Spring Boot")));

        mockMvc.perform(get("/events/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Spring Boot")));

        mockMvc.perform(get("/api/public/clubs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").exists());
    }

    @Test
    void adminDashboard_WhenAnonymous_RedirectsToLogin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "sinhvien@hutech.edu.vn", roles = {"STUDENT"})
    void adminDashboard_WhenStudent_ReturnsForbidden() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@hutech.edu.vn", roles = {"ADMIN"})
    void adminDashboard_WhenAdmin_ReturnsOk() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("PHÒNG CÔNG TÁC SINH VIÊN")));
    }
}
