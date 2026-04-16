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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

    @Mock private UserRepository userRepository;
    @Mock private JwtService jwtService;
    @Mock private PasswordEncoder passwordEncoder;

    private LoginUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new LoginUseCase(userRepository, jwtService, passwordEncoder);
    }

    @Test
    void shouldLoginSuccessfully() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("juan@test.com")
                .password("encoded_password")
                .name("Juan")
                .role(User.UserRole.OWNER)
                .active(true)
                .build();
        when(userRepository.findByEmail("juan@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encoded_password")).thenReturn(true);
        when(jwtService.generateAccessToken(user)).thenReturn("access_token");
        when(jwtService.generateRefreshToken(user)).thenReturn("refresh_token");
        when(userRepository.save(any())).thenReturn(user);

        LoginUseCase.TokenResult result = useCase.execute("juan@test.com", "password123");

        assertThat(result.accessToken()).isEqualTo("access_token");
        assertThat(result.refreshToken()).isEqualTo("refresh_token");
        assertThat(result.user().getEmail()).isEqualTo("juan@test.com");
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        when(userRepository.findByEmail("noexiste@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute("noexiste@test.com", "password"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid email or password");
    }

    @Test
    void shouldThrowWhenUserInactive() {
        User user = User.builder()
                .email("juan@test.com")
                .password("encoded")
                .active(false)
                .build();
        when(userRepository.findByEmail("juan@test.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> useCase.execute("juan@test.com", "password"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("inactive");
    }

    @Test
    void shouldThrowWhenWrongPassword() {
        User user = User.builder()
                .email("juan@test.com")
                .password("encoded")
                .active(true)
                .build();
        when(userRepository.findByEmail("juan@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded")).thenReturn(false);

        assertThatThrownBy(() -> useCase.execute("juan@test.com", "wrong"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid email or password");
    }
}