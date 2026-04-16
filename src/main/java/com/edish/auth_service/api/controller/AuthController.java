package com.edish.auth_service.api.controller;

import com.edish.auth_service.api.AuthApi;
import com.edish.auth_service.api.model.*;
import com.edish.auth_service.application.usecase.*;
import com.edish.auth_service.infrastructure.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final UserMapper userMapper;

    @Override
    public ResponseEntity<TokenResponse> login(LoginRequest request) {
        LoginUseCase.TokenResult result = loginUseCase.execute(
                request.getEmail(), request.getPassword());
        return ResponseEntity.ok(userMapper.toTokenResponse(result));
    }

    @Override
    public ResponseEntity<TokenResponse> refreshToken(RefreshTokenRequest request) {
        LoginUseCase.TokenResult result = refreshTokenUseCase.execute(
                request.getRefreshToken());
        return ResponseEntity.ok(userMapper.toTokenResponse(result));
    }

    @Override
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }
}