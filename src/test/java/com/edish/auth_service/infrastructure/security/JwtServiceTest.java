package com.edish.auth_service.infrastructure.security;

import com.edish.auth_service.domain.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret",
                "test_jwt_secret_key_must_be_at_least_32_chars_long");
        ReflectionTestUtils.setField(jwtService, "expiration", 86400000L);
        ReflectionTestUtils.setField(jwtService, "refreshExpiration", 604800000L);
    }

    @Test
    void shouldGenerateAndValidateAccessToken() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("juan@test.com")
                .role(User.UserRole.OWNER)
                .restaurantId(UUID.randomUUID())
                .build();

        String token = jwtService.generateAccessToken(user);

        assertThat(token).isNotNull();
        assertThat(jwtService.extractEmail(token)).isEqualTo("juan@test.com");
        assertThat(jwtService.extractRole(token)).isEqualTo("OWNER");
        assertThat(jwtService.isTokenValid(token, "juan@test.com")).isTrue();
        assertThat(jwtService.isTokenExpired(token)).isFalse();
    }

    @Test
    void shouldGenerateRefreshToken() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("juan@test.com")
                .role(User.UserRole.STAFF)
                .build();

        String token = jwtService.generateRefreshToken(user);

        assertThat(token).isNotNull();
        assertThat(jwtService.extractEmail(token)).isEqualTo("juan@test.com");
    }

    @Test
    void shouldReturnFalseForInvalidToken() {
        assertThat(jwtService.isTokenValid("invalid.token.here", "juan@test.com")).isFalse();
    }

    @Test
    void shouldExtractRestaurantId() {
        UUID restaurantId = UUID.randomUUID();
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("juan@test.com")
                .role(User.UserRole.OWNER)
                .restaurantId(restaurantId)
                .build();

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.extractRestaurantId(token)).isEqualTo(restaurantId.toString());
    }
}