package com.commercesystem.user.service;

import com.commercesystem.common.exception.ResourceNotFoundException;
import com.commercesystem.user.dto.UserResponse;
import com.commercesystem.user.entity.User;
import com.commercesystem.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with id: " + id));

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .status(user.getStatus().name())
                .role("ADMIN")
                .createdOn(user.getCreatedAt())
                .build();
    }
}
