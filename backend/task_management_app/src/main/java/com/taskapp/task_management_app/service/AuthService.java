package com.taskapp.task_management_app.service;

import com.taskapp.task_management_app.dto.AuthRequest;
import com.taskapp.task_management_app.dto.AuthResponse;
import com.taskapp.task_management_app.dto.RegisterRequest;
import com.taskapp.task_management_app.model.RefreshToken;
import com.taskapp.task_management_app.model.User;
import com.taskapp.task_management_app.repository.RefreshTokenRepository;
import com.taskapp.task_management_app.repository.UserRepository;
import com.taskapp.task_management_app.security.JwtUtils;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService extends BaseService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder, JwtUtils jwtUtils, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        logger.info("Attempting to register user: {}", request.getUsername());

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            logger.warn("Registration failed - username '{}' already exists", request.getUsername());
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            logger.warn("Registration failed - email '{}' already exists", request.getEmail());
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER"); // Default role
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // cleanup any existing refresh tokens
        refreshTokenRepository.deleteByUser(user);

        String accessToken = jwtUtils.generateAccessToken((UserDetails) user);
        String refreshToken = createRefreshToken(user);

        logger.info("User '{}' registered successfully", request.getUsername());
        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse login(AuthRequest request) {
        logger.info("User '{}' attempting to log in", request.getUsername());
        
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        var accessToken = jwtUtils.generateAccessToken((UserDetails) user);
        refreshTokenRepository.deleteByUser(user);
        String refreshToken = createRefreshToken(user);

        logger.info("User '{}' logged in successfully", request.getUsername());
        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse refreshToken(String refreshToken) {
        logger.info("Refreshing access token using refresh token");

        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> {
                    logger.error("Invalid refresh token: {}", refreshToken);
                    return new RuntimeException("Invalid refresh token");
                });

        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(token);
            logger.warn("Refresh token expired for user '{}'", token.getUser().getUsername());
            throw new RuntimeException("Refresh token expired");
        }

        String accessToken = jwtUtils.generateAccessToken((UserDetails) token.getUser());
        logger.info("Access token refreshed successfully for user '{}'", token.getUser().getUsername());
        return new AuthResponse(accessToken, refreshToken);
    }

    private String createRefreshToken(User user) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(LocalDateTime.now().plusSeconds(jwtUtils.getRefreshExpiration() / 1000));
        refreshTokenRepository.save(refreshToken);

        logger.debug("New refresh token created for user '{}'", user.getUsername());
        return refreshToken.getToken();
    }

}
