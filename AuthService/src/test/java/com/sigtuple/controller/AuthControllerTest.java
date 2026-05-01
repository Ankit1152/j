package com.sigtuple.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sigtuple.dto.LoginRequest;
import com.sigtuple.dto.RegisterRequest;
import com.sigtuple.services.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("AuthController Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    private LoginRequest loginRequest;
    private RegisterRequest registerRequest;
    private String jwtToken;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password123");

        registerRequest = new RegisterRequest();
        registerRequest.setEmail("newuser@example.com");
        registerRequest.setPassword("newpassword123");

        jwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.dozjgNryP4J3jVmNHl0w5N_XgL0n3I9PlFUP0THsR8U";
    }

    // ========== LOGIN ENDPOINT TESTS ==========

    @Test
    @DisplayName("Should login successfully with valid credentials")
    void testLoginSuccess() throws Exception {
        // Arrange
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(jwtToken);

        // Act & Assert
        MvcResult result = mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        )
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.token", containsString("eyJ")))
                .andReturn();

        // Verify
        verify(authService, times(1)).login(any(LoginRequest.class));
        assertEquals(200, result.getResponse().getStatus());
    }

    @Test
    @DisplayName("Should return valid JWT token in AuthResponse")
    void testLoginReturnsValidToken() throws Exception {
        // Arrange
        String expectedToken = "valid.jwt.token";
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(expectedToken);

        // Act
        MvcResult result = mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        )
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        String responseBody = result.getResponse().getContentAsString();
        assertTrue(responseBody.contains(expectedToken));
    }

    @Test
    @DisplayName("Should throw exception when user not found during login")
    void testLoginUserNotFound() throws Exception {
        // Arrange
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("User not found"));

        // Act & Assert
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        )
                .andExpect(status().isBadRequest());

        verify(authService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("Should throw exception for invalid credentials")
    void testLoginInvalidCredentials() throws Exception {
        // Arrange
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Invalid credentials"));

        // Act & Assert
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        )
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Invalid credentials")));

        verify(authService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("Should handle missing email in login request")
    void testLoginMissingEmail() throws Exception {
        // Arrange
        loginRequest.setEmail(null);

        // Act & Assert
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        )
                .andExpect(status().isOk()); // Will depend on validation setup

        // Note: Actual behavior depends on whether validation is configured
    }

    @Test
    @DisplayName("Should handle missing password in login request")
    void testLoginMissingPassword() throws Exception {
        // Arrange
        loginRequest.setPassword(null);

        // Act & Assert
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        )
                .andExpect(status().isOk()); // Will depend on validation setup
    }

    @Test
    @DisplayName("Should accept valid email format in login")
    void testLoginWithValidEmail() throws Exception {
        // Arrange
        loginRequest.setEmail("valid.email+tag@example.co.uk");
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(jwtToken);

        // Act & Assert
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()));

        verify(authService, times(1)).login(any(LoginRequest.class));
    }

    // ========== REGISTER ENDPOINT TESTS ==========

    @Test
    @DisplayName("Should register patient successfully")
    void testRegisterSuccess() throws Exception {
        // Arrange
        doNothing().when(authService).registerPatient(any(RegisterRequest.class));

        // Act & Assert
        MvcResult result = mockMvc.perform(
                post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest))
        )
                .andExpect(status().isOk())
                .andExpect(content().string("Patient Registered"))
                .andReturn();

        // Verify
        verify(authService, times(1)).registerPatient(any(RegisterRequest.class));
        assertEquals(200, result.getResponse().getStatus());
    }

    @Test
    @DisplayName("Should return success message after registration")
    void testRegisterReturnsSuccessMessage() throws Exception {
        // Arrange
        doNothing().when(authService).registerPatient(any(RegisterRequest.class));

        // Act
        MvcResult result = mockMvc.perform(
                post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest))
        )
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        String responseBody = result.getResponse().getContentAsString();
        assertEquals("Patient Registered", responseBody);
    }

    @Test
    @DisplayName("Should throw exception if patient already exists during registration")
    void testRegisterPatientAlreadyExists() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Patient already exists"))
                .when(authService).registerPatient(any(RegisterRequest.class));

        // Act & Assert
        mockMvc.perform(
                post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest))
        )
                .andExpect(status().isBadRequest());

        verify(authService, times(1)).registerPatient(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should throw exception if role not found during registration")
    void testRegisterRoleNotFound() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Role PATIENT not found"))
                .when(authService).registerPatient(any(RegisterRequest.class));

        // Act & Assert
        mockMvc.perform(
                post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest))
        )
                .andExpect(status().isBadRequest());

        verify(authService, times(1)).registerPatient(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should handle missing email in register request")
    void testRegisterMissingEmail() throws Exception {
        // Arrange
        registerRequest.setEmail(null);

        // Act & Assert
        mockMvc.perform(
                post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest))
        )
                .andExpect(status().isOk()); // Will depend on validation setup
    }

    @Test
    @DisplayName("Should handle missing password in register request")
    void testRegisterMissingPassword() throws Exception {
        // Arrange
        registerRequest.setPassword(null);

        // Act & Assert
        mockMvc.perform(
                post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest))
        )
                .andExpect(status().isOk()); // Will depend on validation setup
    }

    @Test
    @DisplayName("Should register multiple different users successfully")
    void testRegisterMultipleUsers() throws Exception {
        // Arrange
        doNothing().when(authService).registerPatient(any(RegisterRequest.class));

        RegisterRequest user1 = new RegisterRequest();
        user1.setEmail("user1@example.com");
        user1.setPassword("password1");

        RegisterRequest user2 = new RegisterRequest();
        user2.setEmail("user2@example.com");
        user2.setPassword("password2");

        // Act & Assert
        mockMvc.perform(
                post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user1))
        )
                .andExpect(status().isOk());

        mockMvc.perform(
                post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user2))
        )
                .andExpect(status().isOk());

        verify(authService, times(2)).registerPatient(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should accept valid email format in register")
    void testRegisterWithValidEmail() throws Exception {
        // Arrange
        registerRequest.setEmail("newuser+tag@example.co.uk");
        doNothing().when(authService).registerPatient(any(RegisterRequest.class));

        // Act & Assert
        mockMvc.perform(
                post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest))
        )
                .andExpect(status().isOk());

        verify(authService, times(1)).registerPatient(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should accept strong password in register")
    void testRegisterWithStrongPassword() throws Exception {
        // Arrange
        registerRequest.setPassword("StrongP@ssw0rd!123");
        doNothing().when(authService).registerPatient(any(RegisterRequest.class));

        // Act & Assert
        mockMvc.perform(
                post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest))
        )
                .andExpect(status().isOk());

        verify(authService, times(1)).registerPatient(any(RegisterRequest.class));
    }

    // ========== CONTENT TYPE AND PAYLOAD TESTS ==========

    @Test
    @DisplayName("Should return JSON content type for login")
    void testLoginReturnsJsonContentType() throws Exception {
        // Arrange
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(jwtToken);

        // Act & Assert
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        )
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Should handle empty JSON body for login")
    void testLoginWithEmptyBody() throws Exception {
        // Act & Assert
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
        )
                .andExpect(status().isOk()); // Will depend on validation setup
    }

    @Test
    @DisplayName("Should handle invalid JSON in login request")
    void testLoginWithInvalidJson() throws Exception {
        // Act & Assert
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("invalid json")
        )
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should handle invalid JSON in register request")
    void testRegisterWithInvalidJson() throws Exception {
        // Act & Assert
        mockMvc.perform(
                post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("invalid json")
        )
                .andExpect(status().isBadRequest());
    }

    // ========== EDGE CASE TESTS ==========

    @Test
    @DisplayName("Should handle special characters in email")
    void testLoginWithSpecialCharactersInEmail() throws Exception {
        // Arrange
        loginRequest.setEmail("test+special.chars-123@example.com");
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(jwtToken);

        // Act & Assert
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        )
                .andExpect(status().isOk());

        verify(authService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("Should handle special characters in password")
    void testLoginWithSpecialCharactersInPassword() throws Exception {
        // Arrange
        loginRequest.setPassword("p@ssw0rd!#$%^&*()_+-=[]{}|;:,.<>?");
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(jwtToken);

        // Act & Assert
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        )
                .andExpect(status().isOk());

        verify(authService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("Should call AuthService exactly once per login request")
    void testLoginCallsAuthServiceOnce() throws Exception {
        // Arrange
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(jwtToken);

        // Act
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        );

        // Verify
        verify(authService, times(1)).login(any(LoginRequest.class));
        verifyNoMoreInteractions(authService);
    }

    @Test
    @DisplayName("Should call AuthService exactly once per register request")
    void testRegisterCallsAuthServiceOnce() throws Exception {
        // Arrange
        doNothing().when(authService).registerPatient(any(RegisterRequest.class));

        // Act
        mockMvc.perform(
                post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest))
        );

        // Verify
        verify(authService, times(1)).registerPatient(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should handle very long password")
    void testLoginWithVeryLongPassword() throws Exception {
        // Arrange
        String longPassword = "a".repeat(1000);
        loginRequest.setPassword(longPassword);
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(jwtToken);

        // Act & Assert
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        )
                .andExpect(status().isOk());

        verify(authService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("Should handle whitespace in email and password")
    void testLoginWithWhitespace() throws Exception {
        // Arrange
        loginRequest.setEmail("  test@example.com  ");
        loginRequest.setPassword("  password123  ");
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(jwtToken);

        // Act & Assert
        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        )
                .andExpect(status().isOk());

        verify(authService, times(1)).login(any(LoginRequest.class));
    }
}


