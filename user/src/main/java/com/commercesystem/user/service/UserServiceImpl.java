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
        // System.out.println(user.getRoles());
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .status(user.getStatus().name())
                .role("ADMIN")  // To-Do
                .createdOn(user.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByName(String name) {
        User user = userRepository.findByUsername(name)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with name: " + name));

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .status(user.getStatus().name())
                .role("ADMIN")  // To-Do
                .createdOn(user.getCreatedAt())
                .build();
    }
}
