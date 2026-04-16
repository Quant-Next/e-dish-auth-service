package com.edish.auth_service.api.controller;

import com.edish.auth_service.api.UsersApi;
import com.edish.auth_service.api.model.*;
import com.edish.auth_service.application.usecase.*;
import com.edish.auth_service.domain.entity.User;
import com.edish.auth_service.infrastructure.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class UserController implements UsersApi {

    private final CreateUserUseCase createUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final ListUsersByRestaurantUseCase listUsersByRestaurantUseCase;
    private final UserMapper userMapper;

    @Override
    public ResponseEntity<UserResponse> createUser(CreateUserRequest request) {
        User user = createUserUseCase.execute(
                request.getEmail(),
                request.getPassword(),
                request.getName(),
                request.getRestaurantId(),
                User.UserRole.valueOf(request.getRole().name())
        );
        return ResponseEntity.status(201).body(userMapper.toResponse(user));
    }

    @Override
    public ResponseEntity<UserResponse> getUser(UUID id) {
        return ResponseEntity.ok(userMapper.toResponse(getUserUseCase.execute(id)));
    }

    @Override
    public ResponseEntity<UserResponse> updateUser(UUID id, UpdateUserRequest request) {
        User user = updateUserUseCase.execute(
                id,
                request.getName(),
                request.getPassword(),
                request.getRole() != null
                        ? User.UserRole.valueOf(request.getRole().name()) : null,
                request.getActive()
        );
        return ResponseEntity.ok(userMapper.toResponse(user));
    }

    @Override
    public ResponseEntity<Void> deleteUser(UUID id) {
        deleteUserUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<UserResponse>> listUsersByRestaurant(UUID restaurantId) {
        return ResponseEntity.ok(
                listUsersByRestaurantUseCase.execute(restaurantId)
                        .stream()
                        .map(userMapper::toResponse)
                        .toList()
        );
    }
}