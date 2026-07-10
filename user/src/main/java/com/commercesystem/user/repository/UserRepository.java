package com.commercesystem.user.repository;

import com.commercesystem.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);


    @Query("""
       SELECT DISTINCT u
       FROM User u
       LEFT JOIN FETCH u.roles r
       WHERE u.username = :username
       """)
    Optional<User> findByUsernameWithRoles(String username);


    @Query("""
        SELECT DISTINCT u
        FROM User u
        LEFT JOIN FETCH u.roles r
        LEFT JOIN FETCH r.permissions
        WHERE u.username = :username
    """)
    Optional<User> findByUsernameWithAuthorities(String username);
}
