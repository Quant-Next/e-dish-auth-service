package com.edish.auth_service.application.usecase;

import com.edish.auth_service.domain.entity.User;
import com.edish.auth_service.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListUsersByRestaurantUseCase {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<User> execute(UUID restaurantId) {
        return userRepository.findByRestaurantId(restaurantId);
    }
}