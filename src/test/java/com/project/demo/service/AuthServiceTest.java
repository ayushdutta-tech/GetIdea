package com.project.demo.service;

import com.project.demo.dto.response.AuthResponse;
import com.project.demo.model.RefreshToken;
import com.project.demo.repository.UserRepository;
import com.project.demo.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.AuthenticationManager;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void refreshToken_shouldReturnNewTokens_whenValidRefreshToken() {
        RefreshToken rt = new RefreshToken();
        rt.setToken("old");
        rt.setUsername("alice");

        when(refreshTokenService.findByToken("old")).thenReturn(Optional.of(rt));
        when(jwtUtil.generateToken("alice")).thenReturn("newAccess");

        RefreshToken newRt = new RefreshToken();
        newRt.setToken("new");
        when(refreshTokenService.createRefreshToken("alice")).thenReturn(newRt);

        AuthResponse resp = authService.refreshToken("old");

        assertNotNull(resp);
        assertEquals("newAccess", resp.getAccessToken());
        assertEquals("new", resp.getRefreshToken());
        assertEquals("Bearer", resp.getTokenType());
        verify(refreshTokenService).deleteByToken("old");
    }

    @Test
    void refreshToken_shouldThrow_whenTokenNotFound() {
        when(refreshTokenService.findByToken("bad")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> authService.refreshToken("bad"));
    }

    @Test
    void logout_shouldDeleteRefreshToken() {
        authService.logout("refresh123");
        verify(refreshTokenService).deleteByToken("refresh123");
    }
}
