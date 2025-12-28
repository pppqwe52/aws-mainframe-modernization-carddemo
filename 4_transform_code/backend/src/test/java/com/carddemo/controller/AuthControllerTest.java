package com.carddemo.controller;

import com.carddemo.dto.ApiResponse;
import com.carddemo.dto.SigninRequestDto;
import com.carddemo.dto.SigninResponseDto;
import com.carddemo.dto.UserDto;
import com.carddemo.exception.AuthenticationException;
import com.carddemo.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * AuthController Integration Tests
 * 
 * Tests REST API endpoints for authentication corresponding to COBOL CC00 transaction
 * Covers HTTP layer validation and response handling
 */
@WebMvcTest(controllers = AuthController.class)
@DisplayName("AuthController Tests - Login API (CC00/COSGN00C)")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private AuthService authService;
    
    @MockBean
    private com.carddemo.security.JwtTokenProvider jwtTokenProvider;
    
    @MockBean
    private com.carddemo.security.JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private SigninRequestDto validRequest;
    private SigninResponseDto successResponse;

    @BeforeEach
    void setUp() {
        validRequest = SigninRequestDto.builder()
            .userId("USER0001")
            .password("password")
            .build();
            
        successResponse = SigninResponseDto.builder()
            .token("jwt.token.here")
            .userId("USER0001")
            .userName("Test")
            .userType("U")
            .build();
    }

    // Successful login tests
    @Test
    @DisplayName("POST /v1/auth/signin - Should successfully authenticate user")
    void shouldSuccessfullyAuthenticateUser() throws Exception {
        when(authService.signin(any(SigninRequestDto.class)))
            .thenReturn(successResponse);
            
        mockMvc.perform(post("/v1/auth/signin")
                
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("Login successful"))
            .andExpect(jsonPath("$.data.userId").value("USER0001"))
            .andExpect(jsonPath("$.data.userName").value("Test"))
            .andExpect(jsonPath("$.data.userType").value("U"))
            .andExpect(jsonPath("$.data.token").value("jwt.token.here"))
            .andExpect(cookie().exists("accessToken"))
            .andExpect(cookie().httpOnly("accessToken", true));
    }

    // Validation error tests
    @Test
    @DisplayName("POST /v1/auth/signin - Should reject empty user ID")
    void shouldRejectEmptyUserId() throws Exception {
        SigninRequestDto invalidRequest = SigninRequestDto.builder()
            .userId("")
            .password("password")
            .build();
            
        mockMvc.perform(post("/v1/auth/signin")
                
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
            .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("POST /v1/auth/signin - Should reject empty password")
    void shouldRejectEmptyPassword() throws Exception {
        SigninRequestDto invalidRequest = SigninRequestDto.builder()
            .userId("USER0001")
            .password("")
            .build();
            
        mockMvc.perform(post("/v1/auth/signin")
                
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
            .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("POST /v1/auth/signin - Should reject oversized user ID")
    void shouldRejectOversizedUserId() throws Exception {
        SigninRequestDto invalidRequest = SigninRequestDto.builder()
            .userId("TOOLONGID") // 9 characters, exceeds 8 limit
            .password("password")
            .build();
            
        mockMvc.perform(post("/v1/auth/signin")
                
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
            .andExpect(status().isBadRequest());
    }

    // Authentication failure tests
    @Test
    @DisplayName("POST /v1/auth/signin - Should handle authentication failure")
    void shouldHandleAuthenticationFailure() throws Exception {
        when(authService.signin(any(SigninRequestDto.class)))
            .thenThrow(new AuthenticationException("Invalid user ID or password"));
            
        mockMvc.perform(post("/v1/auth/signin")
                
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
            .andExpect(status().isUnauthorized());
    }

    // Signout tests
    @Test
    @DisplayName("POST /v1/auth/signout - Should successfully sign out user")
    void shouldSuccessfullySignOutUser() throws Exception {
        doNothing().when(authService).signout("USER0001");
        
        mockMvc.perform(post("/v1/auth/signout"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("Logout successful"))
            .andExpect(cookie().exists("accessToken"))
            .andExpect(cookie().maxAge("accessToken", 0));
    }
    
    @Test
    @DisplayName("POST /v1/auth/signout - Should handle signout without authentication")
    void shouldHandleSignoutWithoutAuthentication() throws Exception {
        mockMvc.perform(post("/v1/auth/signout"))
            .andExpect(status().isOk());
    }

    // Get current user tests
    @Test
    @DisplayName("GET /v1/auth/me - Should get current user information")
    void shouldGetCurrentUserInformation() throws Exception {
        UserDto userDto = UserDto.builder()
            .userId("USER0001")
            .firstName("Test")
            .lastName("User")
            .userType("U")
            .build();
            
        when(authService.getCurrentUser("USER0001"))
            .thenReturn(userDto);
            
        mockMvc.perform(get("/v1/auth/me"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.userId").value("USER0001"))
            .andExpect(jsonPath("$.data.firstName").value("Test"))
            .andExpect(jsonPath("$.data.lastName").value("User"))
            .andExpect(jsonPath("$.data.userType").value("U"));
    }
    
    @Test
    @DisplayName("GET /v1/auth/me - Should handle current user without authentication")
    void shouldHandleCurrentUserWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/v1/auth/me"))
            .andExpect(status().isOk());
    }

    // Malformed request tests
    @Test
    @DisplayName("POST /v1/auth/signin - Should handle malformed JSON")
    void shouldHandleMalformedJson() throws Exception {
        mockMvc.perform(post("/v1/auth/signin")
                
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid json"))
            .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("POST /v1/auth/signin - Should handle missing content type")
    void shouldHandleMissingContentType() throws Exception {
        mockMvc.perform(post("/v1/auth/signin")
                
                .content(objectMapper.writeValueAsString(validRequest)))
            .andExpect(status().isUnsupportedMediaType());
    }
}
