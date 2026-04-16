package com.edish.auth_service.application.usecase;

import com.edish.auth_service.domain.entity.User;
import com.edish.auth_service.domain.repository.UserRepository;
import com.edish.auth_service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User execute(UUID id, String name, String password,
                        User.UserRole role, Boolean active) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        if (name != null) user.setName(name);
        if (password != null) user.setPassword(passwordEncoder.encode(password));
        if (role != null) user.setRole(role);
        if (active != null) user.setActive(active);

        return userRepository.save(user);
    }
}