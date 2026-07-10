package com.commercesystem.user.dto;


import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserRequest {
    private String username;

    private String password;

    private String email;

    private String role;
}
