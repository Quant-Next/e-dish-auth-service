package com.edish.auth_service.application.usecase;

import com.edish.auth_service.domain.entity.User;
import com.edish.auth_service.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LogoutUseCaseTest {

    @Mock private UserRepository userRepository;
    private LogoutUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new LogoutUseCase(userRepository);
    }

    @Test
    void shouldClearRefreshToken() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("juan@test.com")
                .refreshToken("old_token")
                .build();
        when(userRepository.findByEmail("juan@test.com")).thenReturn(Optional.of(user));

        useCase.execute("juan@test.com");

        verify(userRepository).save(any());
    }

    @Test
    void shouldDoNothingWhenUserNotFound() {
        when(userRepository.findByEmail("noexiste@test.com")).thenReturn(Optional.empty());

        useCase.execute("noexiste@test.com");

        verify(userRepository).findByEmail("noexiste@test.com");
    }
}