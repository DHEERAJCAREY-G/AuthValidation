package com.example.authapp.service;

import com.example.authapp.dto.LoginRequest;
import com.example.authapp.dto.SigninRequest;
import com.example.authapp.dto.UserProfileResponse;
import com.example.authapp.entity.User;
import com.example.authapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private UserRepository userRepository;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        authService = new AuthService(userRepository);
    }

    @Test
    void signinTrimsUsernameAndStoresEncodedPassword() {
        SigninRequest request = new SigninRequest();
        request.setUsername(" jane ");
        request.setPassword("password123");
        when(userRepository.existsByUsername("jane")).thenReturn(false);

        authService.signin(request);

        var savedUser = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedUser.capture());
        assertEquals("jane", savedUser.getValue().getUsername());
        assertNotEquals("password123", savedUser.getValue().getPassword());
        assertTrue(new BCryptPasswordEncoder().matches(
                "password123",
                savedUser.getValue().getPassword()
        ));
    }

    @Test
    void signinRejectsDuplicateUsername() {
        SigninRequest request = new SigninRequest();
        request.setUsername("jane");
        request.setPassword("password123");
        when(userRepository.existsByUsername("jane")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.signin(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginAcceptsMatchingPassword() {
        LoginRequest request = loginRequest("jane", "password123");
        when(userRepository.findByUsername("jane"))
                .thenReturn(Optional.of(user(42L, "jane", "password123")));

        authService.login(request);

        verify(userRepository).findByUsername("jane");
    }

    @Test
    void loginRejectsInvalidPassword() {
        LoginRequest request = loginRequest("jane", "wrongPass123");
        when(userRepository.findByUsername("jane"))
                .thenReturn(Optional.of(user(42L, "jane", "password123")));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    @Test
    void loginRejectsUnknownUsername() {
        LoginRequest request = loginRequest("missing", "password123");
        when(userRepository.findByUsername("missing"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    @Test
    void getUserProfileReturnsIdAndUsername() {
        when(userRepository.findByUsername("jane"))
                .thenReturn(Optional.of(user(42L, "jane", "password123")));

        UserProfileResponse profile = authService.getUserProfile(" jane ");

        assertEquals(42L, profile.id());
        assertEquals("jane", profile.username());
    }

    @Test
    void getUserProfileRejectsUnknownUsername() {
        when(userRepository.findByUsername("missing"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.getUserProfile("missing")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    private LoginRequest loginRequest(String username, String password) {
        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);
        return request;
    }

    private User user(Long id, String username, String rawPassword) {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", id);
        user.setUsername(username);
        user.setPassword(new BCryptPasswordEncoder().encode(rawPassword));
        return user;
    }
}
