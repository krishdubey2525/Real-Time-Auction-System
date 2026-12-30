package com.auction.auction_system.controller;



import com.auction.auction_system.entity.Role;
import com.auction.auction_system.service.AuthService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockHttpSession;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    // 1. Test successful registration
    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        String email = "user" + UUID.randomUUID() + "@gmail.com";

        String requestBody = """
                {
                    "name": "Rahul",
                    "email": "%s",
                    "password": "Rahul@123",
                    "role": "BUYER"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.name").value("Rahul"))
                .andExpect(jsonPath("$.role").value("BUYER"));
    }

    // 2. Test duplicate email registration
    @Test
    void shouldRejectDuplicateEmailRegistration() throws Exception {

        String email = "duplicate" + UUID.randomUUID() + "@gmail.com";

        String requestBody = """
                {
                    "name": "Rahul",
                    "email": "%s",
                    "password": "Rahul@123",
                    "role": "BUYER"
                }
                """.formatted(email);

        // First registration
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        // Second registration with same email
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());
    }

    // 3. Test successful login
    @Test
    void shouldLoginUserSuccessfully() throws Exception {

        String email = "login" + UUID.randomUUID() + "@gmail.com";

        // Register user first
        authService.registerUser(
                new com.auction.auction_system.dto.RegisterRequest(
                        "Rahul",
                        email,
                        "Rahul@123",
                        Role.BUYER
                )
        );

        String loginRequest = """
                {
                    "email": "%s",
                    "password": "Rahul@123"
                }
                """.formatted(email);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("BUYER"))
                .andReturn();

        // Verify that login created an HTTP session
        assertNotNull(result.getRequest().getSession(false));
    }

    // 4. Test login with incorrect password
    @Test
    void shouldRejectLoginWithIncorrectPassword() throws Exception {

        String email = "wrongpass" + UUID.randomUUID() + "@gmail.com";

        authService.registerUser(
                new com.auction.auction_system.dto.RegisterRequest(
                        "Rahul",
                        email,
                        "Rahul@123",
                        Role.BUYER
                )
        );

        String loginRequest = """
                {
                    "email": "%s",
                    "password": "WrongPassword"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest))
                .andExpect(status().is4xxClientError());
    }

    // 5. Test logout
    @Test
    void shouldLogoutUserSuccessfully() throws Exception {

        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/api/auth/logout")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string("Logout successful"));

        assertTrue(session.isInvalid());
    }
}
