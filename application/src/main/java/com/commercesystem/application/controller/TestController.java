package com.commercesystem.application.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/")
@RequiredArgsConstructor
@Slf4j
public class TestController {

    private final PasswordEncoder passwordEncoder;

    @GetMapping("/passwords")
    @PreAuthorize("hasAuthority('MANAGE_USERS')")
    public Map<String, String> encodePasswords() {
        return Map.of(
                "admin", passwordEncoder.encode("admin123"),
                "customer1", passwordEncoder.encode("cust123"),
                "customer2", passwordEncoder.encode("cust123"),
                "support1", passwordEncoder.encode("supt123")
        );
    }
}
