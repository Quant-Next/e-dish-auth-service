package com.edish.auth_service.application.usecase;

import com.edish.auth_service.domain.entity.User;
import com.edish.auth_service.domain.repository.UserRepository;
import com.edish.auth_service.infrastructure.security.JwtService;
import com.edish.auth_service.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefreshTokenUseCase {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Transactional
    public LoginUseCase.TokenResult execute(String refreshToken) {
        User user = userRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new BusinessException("INVALID_REFRESH_TOKEN",
                        "Invalid or expired refresh token"));

        if (jwtService.isTokenExpired(refreshToken)) {
            throw new BusinessException("REFRESH_TOKEN_EXPIRED",
                    "Refresh token has expired, please login again");
        }

        String newAccessToken = jwtService.generateAccessToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);

        user.setRefreshToken(newRefreshToken);
        userRepository.save(user);

        return new LoginUseCase.TokenResult(newAccessToken, newRefreshToken, user);
    }
}