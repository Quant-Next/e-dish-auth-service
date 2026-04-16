package com.edish.auth_service.infrastructure.mapper;

import com.edish.auth_service.api.model.TokenResponse;
import com.edish.auth_service.api.model.UserResponse;
import com.edish.auth_service.application.usecase.LoginUseCase;
import com.edish.auth_service.domain.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private UserMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new UserMapper();
    }

    @Test
    void shouldMapUserToResponse() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("juan@test.com")
                .name("Juan")
                .role(User.UserRole.OWNER)
                .restaurantId(UUID.randomUUID())
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        UserResponse response = mapper.toResponse(user);

        assertThat(response.getEmail()).isEqualTo("juan@test.com");
        assertThat(response.getName()).isEqualTo("Juan");
        assertThat(response.getRole()).isEqualTo("OWNER");
        assertThat(response.getActive()).isTrue();
        assertThat(response.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldMapTokenResult() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("juan@test.com")
                .name("Juan")
                .role(User.UserRole.STAFF)
                .active(true)
                .build();
        LoginUseCase.TokenResult result = new LoginUseCase.TokenResult(
                "access_token", "refresh_token", user);

        TokenResponse response = mapper.toTokenResponse(result);

        assertThat(response.getAccessToken()).isEqualTo("access_token");
        assertThat(response.getRefreshToken()).isEqualTo("refresh_token");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getExpiresIn()).isEqualTo(86400);
        assertThat(response.getUser().getEmail()).isEqualTo("juan@test.com");
    }

    @Test
    void shouldHandleNullRole() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("juan@test.com")
                .name("Juan")
                .build();

        UserResponse response = mapper.toResponse(user);

        assertThat(response.getRole()).isNull();
        assertThat(response.getCreatedAt()).isNotNull();
    }
}