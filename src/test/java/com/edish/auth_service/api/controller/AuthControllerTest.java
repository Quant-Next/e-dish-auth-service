package com.edish.auth_service.api.controller;

import com.edish.auth_service.application.usecase.LoginUseCase;
import com.edish.auth_service.application.usecase.LogoutUseCase;
import com.edish.auth_service.application.usecase.RefreshTokenUseCase;
import com.edish.auth_service.domain.entity.User;
import com.edish.auth_service.infrastructure.mapper.UserMapper;
import com.edish.auth_service.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(com.edish.auth_service.shared.config.SecurityConfig.class)
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private LoginUseCase loginUseCase;
    @MockitoBean private RefreshTokenUseCase refreshTokenUseCase;
    @MockitoBean private LogoutUseCase logoutUseCase;
    @MockitoBean private UserMapper userMapper;

    @Test
    void login_shouldReturn200() throws Exception {
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("juan@test.com")
                .role(User.UserRole.OWNER)
                .active(true)
                .build();
        LoginUseCase.TokenResult result = new LoginUseCase.TokenResult(
                "access_token", "refresh_token", user);
        when(loginUseCase.execute(any(), any())).thenReturn(result);
        when(userMapper.toTokenResponse(result))
                .thenReturn(new com.edish.auth_service.api.model.TokenResponse());

        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "juan@test.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void login_shouldReturn400WhenInvalidCredentials() throws Exception {
        when(loginUseCase.execute(any(), any()))
                .thenThrow(new BusinessException("INVALID_CREDENTIALS", "Invalid credentials"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "wrong@test.com",
                                  "password": "wrong"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void refreshToken_shouldReturn200() throws Exception {
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("juan@test.com")
                .role(User.UserRole.OWNER)
                .active(true)
                .build();
        LoginUseCase.TokenResult result = new LoginUseCase.TokenResult(
                "new_access", "new_refresh", user);
        when(refreshTokenUseCase.execute(any())).thenReturn(result);
        when(userMapper.toTokenResponse(result))
                .thenReturn(new com.edish.auth_service.api.model.TokenResponse());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "old_refresh_token"
                                }
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void logout_shouldReturn204() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout")
                        .with(csrf())
                        .with(user("juan@test.com").roles("OWNER")))
                .andExpect(status().isNoContent());
    }
}