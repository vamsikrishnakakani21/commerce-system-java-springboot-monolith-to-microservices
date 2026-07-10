package com.commercesystem.user.service;

import com.commercesystem.user.dto.UserResponse;

public interface UserService {
    UserResponse getUserById(Long id);

    UserResponse getUserByName(String name);
}
