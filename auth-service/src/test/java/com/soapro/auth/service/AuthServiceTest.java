package com.soapro.auth.service;

import com.soapro.auth.dto.AuthResponse;
import com.soapro.auth.dto.LoginRequest;
import com.soapro.auth.dto.RegisterRequest;
import com.soapro.auth.entity.User;
import com.soapro.auth.exception.UserAlreadyExistsException;
import com.soapro.auth.repository.UserRepository;
import com.soapro.auth.security.JwtProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtProvider jwtProvider;

    @InjectMocks
    private AuthService authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .username("john_doe")
                .email("john@example.com")
                .password("encoded_pass")
                .role("ROLE_STUDENT")
                .build();
    }

    @Test
    @DisplayName("Register - Success Scenario")
    void register_Success() {
        RegisterRequest request = new RegisterRequest("john_doe", "john@example.com", "Password@123");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(request.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded_pass");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("john_doe", response.getUsername());
        assertEquals("john@example.com", response.getEmail());
        assertEquals("ROLE_STUDENT", response.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Register - Duplicate Email Scenario")
    void register_DuplicateEmail_ThrowsException() {
        RegisterRequest request = new RegisterRequest("john_doe", "john@example.com", "Password@123");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Login - Success Scenario")
    void login_Success() {
        LoginRequest request = new LoginRequest("john@example.com", "Password@123");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("Password@123", "encoded_pass")).thenReturn(true);
        when(jwtProvider.generateToken(1L, "john_doe", "john@example.com", "ROLE_STUDENT")).thenReturn("mocked.jwt.token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mocked.jwt.token", response.getToken());
        assertEquals("john_doe", response.getUsername());
    }

    @Test
    @DisplayName("Login - Invalid Password Scenario")
    void login_InvalidPassword_ThrowsException() {
        LoginRequest request = new LoginRequest("john@example.com", "WrongPassword");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("WrongPassword", "encoded_pass")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
    }

    @Test
    @DisplayName("Register - Admin Role Success Scenario")
    void register_AdminRole_Success() {
        RegisterRequest request = new RegisterRequest("admin_user", "admin@example.com", "Password@123", "ROLE_ADMIN");
        User adminUser = User.builder()
                .id(2L)
                .username("admin_user")
                .email("admin@example.com")
                .password("encoded_pass")
                .role("ROLE_ADMIN")
                .build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(request.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded_pass");
        when(userRepository.save(any(User.class))).thenReturn(adminUser);

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("ROLE_ADMIN", response.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }
}
