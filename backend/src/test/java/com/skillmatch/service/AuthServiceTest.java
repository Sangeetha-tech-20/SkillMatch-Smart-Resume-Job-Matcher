package com.skillmatch.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.stubbing.Answer;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.skillmatch.dto.auth.LoginRequest;
import com.skillmatch.dto.auth.RegisterRequest;
import com.skillmatch.entity.User;
import com.skillmatch.exception.InvalidCredentialsException;
import com.skillmatch.repository.UserRepository;
import com.skillmatch.security.JwtService;

@SuppressWarnings("null")
class AuthServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void registerCreatesUserAndAuthResponse() {
        when(userRepository.existsByEmailIgnoreCase("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password1")).thenReturn("hashed-password");
        when(jwtService.generateToken("test@example.com")).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);
        when(userRepository.save(any(User.class))).thenAnswer((Answer<User>) invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        var response = authService.register(new RegisterRequest(
                "Test User", "test@example.com", "Password1"));

        assertEquals("jwt-token", response.accessToken());
        assertEquals("Test User", response.user().fullName());
    }

    @Test
    void loginRejectsInvalidPassword() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPasswordHash("hashed-password");
        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest(
                        "test@example.com", "WrongPassword1", false)));
    }
}
