package com.edish.auth_service.application.usecase;

import com.edish.auth_service.domain.entity.User;
import com.edish.auth_service.domain.repository.UserRepository;
import com.edish.auth_service.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetUserUseCaseTest {

    @Mock private UserRepository userRepository;
    private GetUserUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetUserUseCase(userRepository);
    }

    @Test
    void shouldReturnUser() {
        UUID id = UUID.randomUUID();
        User user = User.builder().id(id).email("juan@test.com").build();
        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        User result = useCase.execute(id);

        assertThat(result.getId()).isEqualTo(id);
    }

    @Test
    void shouldThrowWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}