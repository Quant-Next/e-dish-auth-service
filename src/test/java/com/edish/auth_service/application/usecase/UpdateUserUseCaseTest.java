package com.edish.auth_service.application.usecase;

import com.edish.auth_service.domain.entity.User;
import com.edish.auth_service.domain.repository.UserRepository;
import com.edish.auth_service.shared.exception.ResourceNotFoundException;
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
class UpdateUserUseCaseTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;

    private UpdateUserUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new UpdateUserUseCase(userRepository, passwordEncoder);
    }

    @Test
    void shouldUpdateUser() {
        UUID id = UUID.randomUUID();
        User user = User.builder().id(id).name("Juan").role(User.UserRole.STAFF).active(true).build();
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        User result = useCase.execute(id, "María", null, User.UserRole.KITCHEN, null);

        assertThat(result.getName()).isEqualTo("María");
        assertThat(result.getRole()).isEqualTo(User.UserRole.KITCHEN);
    }

    @Test
    void shouldThrowWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(id, null, null, null, null))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}