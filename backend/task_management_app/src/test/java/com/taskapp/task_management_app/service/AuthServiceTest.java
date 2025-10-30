package com.taskapp.task_management_app.service;

import com.taskapp.task_management_app.dto.AuthRequest;
import com.taskapp.task_management_app.dto.AuthResponse;
import com.taskapp.task_management_app.dto.RegisterRequest;
import com.taskapp.task_management_app.model.RefreshToken;
import com.taskapp.task_management_app.model.User;
import com.taskapp.task_management_app.repository.RefreshTokenRepository;
import com.taskapp.task_management_app.repository.UserRepository;
import com.taskapp.task_management_app.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private AuthenticationManager authenticationManager;

    private AuthService authService;

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(userRepository, refreshTokenRepository, passwordEncoder, jwtUtils, authenticationManager);
    }

    @Test
    void register_success() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setEmail("test@example.com");
        request.setPassword("password");

        when(userRepository.findByUsername(any())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtUtils.generateAccessToken(any())).thenReturn("accessToken");
        when(refreshTokenRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AuthResponse response = authService.register(request);

        assertNotNull(response.getAccessToken());
        assertNotNull(response.getRefreshToken());
        verify(userRepository, times(1)).save(any(User.class));
    }

    // Test Registration Fails Due To Existing Username
    @Test
    void register_existingUsername_throwsException() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setEmail("test@example.com");
        request.setPassword("password");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(new User()));

        Exception exception = assertThrows(RuntimeException.class, () -> authService.register(request));
        assertTrue(exception.getMessage().contains("Username already exists"));
    }

    // Test Successful Login
    @Test
    void login_success() {
        AuthRequest request = new AuthRequest();
        request.setUsername("testuser");
        request.setPassword("password");

        User user = new User();
        user.setUsername("testuser");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(jwtUtils.generateAccessToken(user)).thenReturn("accessToken");
        when(refreshTokenRepository.save(any())).thenReturn(new RefreshToken());

        AuthResponse response = authService.login(request);

        assertNotNull(response.getAccessToken());
        assertNotNull(response.getRefreshToken());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    // Test Login With Invalid Credentials
    @Test
    void login_invalidCredentials_throwsException() {
        AuthRequest request = new AuthRequest();
        request.setUsername("invalid");
        request.setPassword("wrong");

        when(userRepository.findByUsername("invalid")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> authService.login(request));
        assertTrue(exception.getMessage().contains("User not found"));
    }

    // Test Refresh Token Success
    @Test
    void refresh_success() {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("validRefreshToken");
        refreshToken.setUser(new User());
        refreshToken.setExpiryDate(LocalDateTime.now().plusMinutes(10));

        when(refreshTokenRepository.findByToken("validRefreshToken")).thenReturn(Optional.of(refreshToken));
        when(jwtUtils.generateAccessToken(any())).thenReturn("newAccessToken");

        AuthResponse response = authService.refreshToken("validRefreshToken");

        assertEquals("newAccessToken", response.getAccessToken());
        assertEquals("validRefreshToken", response.getRefreshToken());
    }

    // Test Tefresh Token Expired
    @Test
    void refresh_expiredToken_throwsException() {
        RefreshToken expired = new RefreshToken();
        expired.setToken("expiredToken");
        expired.setUser(new User());
        expired.setExpiryDate(LocalDateTime.now().minusMinutes(5));

        when(refreshTokenRepository.findByToken("expiredToken")).thenReturn(Optional.of(expired));

        Exception exception = assertThrows(RuntimeException.class, () -> authService.refreshToken("expiredToken"));
        assertTrue(exception.getMessage().contains("Refresh token expired"));
    }

    // Test Refresh Token Not Found
    @Test
    void refresh_invalidToken_throwsException() {
        when(refreshTokenRepository.findByToken("invalidToken")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> authService.refreshToken("invalidToken"));
        assertTrue(exception.getMessage().contains("Invalid refresh token"));
    }

}
