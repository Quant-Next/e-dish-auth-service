package com.edish.auth_service.application.usecase;

import com.edish.auth_service.domain.entity.User;
import com.edish.auth_service.domain.repository.UserRepository;
import com.edish.auth_service.infrastructure.security.JwtService;
import com.edish.auth_service.shared.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefreshTokenUseCaseTest {

    @Mock private UserRepository userRepository;
    @Mock private JwtService jwtService;

    private RefreshTokenUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RefreshTokenUseCase(userRepository, jwtService);
    }

    @Test
    void shouldRefreshTokenSuccessfully() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("juan@test.com")
                .role(User.UserRole.OWNER)
                .active(true)
                .build();
        when(userRepository.findByRefreshToken("old_refresh")).thenReturn(Optional.of(user));
        when(jwtService.isTokenExpired("old_refresh")).thenReturn(false);
        when(jwtService.generateAccessToken(user)).thenReturn("new_access");
        when(jwtService.generateRefreshToken(user)).thenReturn("new_refresh");
        when(userRepository.save(any())).thenReturn(user);

        LoginUseCase.TokenResult result = useCase.execute("old_refresh");

        assertThat(result.accessToken()).isEqualTo("new_access");
        assertThat(result.refreshToken()).isEqualTo("new_refresh");
    }

    @Test
    void shouldThrowWhenRefreshTokenNotFound() {
        when(userRepository.findByRefreshToken("invalid")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute("invalid"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid or expired refresh token");
    }

    @Test
    void shouldThrowWhenRefreshTokenExpired() {
        User user = User.builder().id(UUID.randomUUID()).build();
        when(userRepository.findByRefreshToken("expired")).thenReturn(Optional.of(user));
        when(jwtService.isTokenExpired("expired")).thenReturn(true);

        assertThatThrownBy(() -> useCase.execute("expired"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("expired");
    }
}