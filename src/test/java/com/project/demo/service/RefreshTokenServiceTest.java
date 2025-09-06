package com.project.demo.service;

import com.project.demo.model.RefreshToken;
import com.project.demo.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void verifyExpiration_shouldThrowWhenExpired() {
        RefreshToken expired = new RefreshToken();
        expired.setToken("expired-token");
        expired.setExpiryDate(Instant.now().minusSeconds(3600));

        assertThrows(RuntimeException.class, () -> {
            refreshTokenService.verifyExpiration(expired);
        });
    }

    @Test
    void verifyExpiration_shouldPassWhenNotExpired() {
        RefreshToken valid = new RefreshToken();
        valid.setToken("valid-token");
        valid.setExpiryDate(Instant.now().plusSeconds(3600));

        RefreshToken result = refreshTokenService.verifyExpiration(valid);

        assertEquals("valid-token", result.getToken());
    }

    @Test
    void deleteByToken_shouldCallRepository() {
        refreshTokenService.deleteByToken("token123");
        verify(refreshTokenRepository).deleteByToken("token123");
    }
}
