package com.example.feed.repositary;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.feed.entity.User;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByPhoneNumber(String phoneNumber);

    Optional<User> findByUsername(String username);

    Optional<User> findByUsernameOrPhoneNumber(
            String username,
            String phoneNumber);
}