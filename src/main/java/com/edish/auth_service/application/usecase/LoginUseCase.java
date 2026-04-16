package com.edish.auth_service.application.usecase;

import com.edish.auth_service.domain.entity.User;
import com.edish.auth_service.domain.repository.UserRepository;
import com.edish.auth_service.infrastructure.security.JwtService;
import com.edish.auth_service.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoginUseCase {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public TokenResult execute(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("INVALID_CREDENTIALS",
                        "Invalid email or password"));

        if (!user.getActive()) {
            throw new BusinessException("USER_INACTIVE", "User account is inactive");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("INVALID_CREDENTIALS", "Invalid email or password");
        }

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        return new TokenResult(accessToken, refreshToken, user);
    }

    public record TokenResult(String accessToken, String refreshToken, User user) {}
}