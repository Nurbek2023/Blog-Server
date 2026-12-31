package com.codeNurbek.blogserver;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FollowSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void feedRequiresJwt() throws Exception {
        mockMvc.perform(get("/api/post/feed"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void followsEndpointsRequireJwt() throws Exception {
        mockMvc.perform(get("/api/follows/bob"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/follows/bob"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/follows/bob"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void publicPostEndpointsStayOpen() throws Exception {
        mockMvc.perform(get("/api/post"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/post/author/nobody"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/post?language=KY"))
                .andExpect(status().isOk());
    }
}
