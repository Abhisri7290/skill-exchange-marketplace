package com.skillexchange;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 1. Registration without a request body
    @Test
    void registerWithoutRequestBodyShouldReturnClientError()
            throws Exception {

        mockMvc.perform(post("/api/auth/register"))
                .andExpect(status().is4xxClientError());
    }

    // 2. Login without a request body
    @Test
    void loginWithoutRequestBodyShouldReturnClientError()
            throws Exception {

        mockMvc.perform(post("/api/auth/login"))
                .andExpect(status().is4xxClientError());
    }

    // 3. Registration with an empty JSON object
    @Test
    void registerWithEmptyJsonShouldReturnClientError()
            throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().is4xxClientError());
    }

    // 4. Login with an empty JSON object
    @Test
    void loginWithEmptyJsonShouldReturnClientError()
            throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().is4xxClientError());
    }

    // 5. Login with invalid credentials
    @Test
    void loginWithInvalidCredentialsShouldReturnUnauthorized()
            throws Exception {

        String requestBody = """
                {
                    "email": "invalid-user-12345@example.com",
                    "password": "WrongPassword123!"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }

    // 6. Protected endpoint without a token
    // Current security configuration returns 403 for this request.
    @Test
    void accessProtectedEndpointWithoutTokenShouldReturnForbidden()
            throws Exception {

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    // 7. Registration should reject an invalid email format
    @Test
    void registerWithInvalidEmailShouldReturnClientError()
            throws Exception {

        String requestBody = """
                {
                    "fullName": "Test User",
                    "email": "not-an-email",
                    "password": "TestPassword123!"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().is4xxClientError());
    }

    // 8. Registration should reject a missing email
    @Test
    void registerWithoutEmailShouldReturnClientError()
            throws Exception {

        String requestBody = """
                {
                    "fullName": "Test User",
                    "password": "TestPassword123!"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().is4xxClientError());
    }

    // 9. Registration should reject a missing password
    @Test
    void registerWithoutPasswordShouldReturnClientError()
            throws Exception {

        String requestBody = """
                {
                    "fullName": "Test User",
                    "email": "missing-password-12345@example.com"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().is4xxClientError());
    }

    // 10. Login should reject a missing password
    @Test
    void loginWithoutPasswordShouldReturnClientError()
            throws Exception {

        String requestBody = """
                {
                    "email": "invalid-user-12345@example.com"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().is4xxClientError());
    }

    // 11. Login should reject a missing email
    @Test
    void loginWithoutEmailShouldReturnClientError()
            throws Exception {

        String requestBody = """
                {
                    "password": "WrongPassword123!"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().is4xxClientError());
    }

    // 12. Check that the protected endpoint rejects an invalid token
    @Test
    void accessProtectedEndpointWithInvalidTokenShouldReturnClientError()
            throws Exception {

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().is4xxClientError());
    }
}
