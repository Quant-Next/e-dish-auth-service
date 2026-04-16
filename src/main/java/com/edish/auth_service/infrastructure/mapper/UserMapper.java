package com.edish.auth_service.infrastructure.mapper;

import com.edish.auth_service.api.model.TokenResponse;
import com.edish.auth_service.api.model.UserResponse;
import com.edish.auth_service.application.usecase.LoginUseCase;
import com.edish.auth_service.domain.entity.User;
import org.springframework.stereotype.Component;

import java.time.ZoneOffset;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setName(user.getName());
        response.setRole(user.getRole() != null ? user.getRole().name() : null);
        response.setRestaurantId(user.getRestaurantId());
        response.setActive(user.getActive());
        if (user.getCreatedAt() != null) {
            response.setCreatedAt(user.getCreatedAt().atOffset(ZoneOffset.UTC));
        }
        return response;
    }

    public TokenResponse toTokenResponse(LoginUseCase.TokenResult result) {
        TokenResponse response = new TokenResponse();
        response.setAccessToken(result.accessToken());
        response.setRefreshToken(result.refreshToken());
        response.setTokenType("Bearer");
        response.setExpiresIn(86400);
        response.setUser(toResponse(result.user()));
        return response;
    }
}