package com.example.booking;

import com.example.booking.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "app.jwt.secret=test-secret-key-that-is-at-least-32-characters-long",
        "app.jwt.expiration-ms=3600000"
})
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Test
    void unauthenticatedRequestShouldReturn401() throws Exception {

        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userShouldBeAllowedToReadResources() throws Exception {

        String token = jwtService.generate("user", "USER");

        mockMvc.perform(get("/api/resources")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void userShouldNotBeAllowedToCreateResource() throws Exception {

        String token = jwtService.generate("user", "USER");

        mockMvc.perform(post("/api/resources")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Security Test Resource",
                                    "description": "USER should not create this",
                                    "price": 1000.00,
                                    "available": true
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminShouldBeAllowedToCreateResource() throws Exception {

        String token = jwtService.generate("admin", "ADMIN");

        mockMvc.perform(post("/api/resources")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Admin Test Resource",
                                    "description": "Created by ADMIN",
                                    "price": 2000.00,
                                    "available": true
                                }
                                """))
                .andExpect(status().isCreated());
    }
}