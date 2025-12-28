package com.carddemo.controller;

import com.carddemo.dto.SigninRequestDto;
import com.carddemo.dto.SigninResponseDto;
import com.carddemo.dto.UserDto;
import com.carddemo.exception.AuthenticationException;
import com.carddemo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AuthController Unit Tests
 * 
 * Simple unit tests for AuthController business logic
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthController Unit Tests - Login API (CC00/COSGN00C)")
class AuthControllerUnitTest {

    @Mock
    private AuthService authService;
    
    @InjectMocks
    private AuthController authController;
    
    private SigninRequestDto validRequest;
    private SigninResponseDto successResponse;

    @BeforeEach
    void setUp() {
        // Set up the @Value fields using reflection
        ReflectionTestUtils.setField(authController, "cookieName", "accessToken");
        ReflectionTestUtils.setField(authController, "cookieMaxAge", 900);
        ReflectionTestUtils.setField(authController, "cookieSecure", false);
        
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

    @Test
    @DisplayName("signin - Should successfully authenticate user")
    void shouldSuccessfullyAuthenticateUser() throws Exception {
        // Given
        when(authService.signin(any(SigninRequestDto.class)))
            .thenReturn(successResponse);
        MockHttpServletResponse response = new MockHttpServletResponse();
            
        // When
        ResponseEntity<?> result = authController.signin(validRequest, response);
        
        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(response.getCookie("accessToken"));
        assertEquals("jwt.token.here", response.getCookie("accessToken").getValue());
        assertTrue(response.getCookie("accessToken").isHttpOnly());
    }

    @Test
    @DisplayName("signin - Should handle authentication failure")
    void shouldHandleAuthenticationFailure() throws Exception {
        // Given
        when(authService.signin(any(SigninRequestDto.class)))
            .thenThrow(new AuthenticationException("Invalid user ID or password"));
        MockHttpServletResponse response = new MockHttpServletResponse();
            
        // When & Then
        assertThrows(AuthenticationException.class, () -> {
            authController.signin(validRequest, response);
        });
    }

    @Test
    @DisplayName("getCurrentUser - Should get current user information")
    void shouldGetCurrentUserInformation() throws Exception {
        // Given
        UserDto userDto = UserDto.builder()
            .userId("USER0001")
            .firstName("Test")
            .lastName("User")
            .userType("U")
            .build();
            
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("USER0001");
        
        when(authService.getCurrentUser("USER0001"))
            .thenReturn(userDto);
            
        // When
        ResponseEntity<?> result = authController.getCurrentUser(authentication);
        
        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    @DisplayName("signout - Should successfully sign out user")
    void shouldSuccessfullySignOutUser() throws Exception {
        // Given
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("USER0001");
        
        doNothing().when(authService).signout("USER0001");
        MockHttpServletResponse response = new MockHttpServletResponse();
        
        // When
        ResponseEntity<?> result = authController.signout(authentication, response);
        
        // Then
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(response.getCookie("accessToken"));
        assertEquals(0, response.getCookie("accessToken").getMaxAge());
    }
}
