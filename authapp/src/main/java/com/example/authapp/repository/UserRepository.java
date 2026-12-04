package com.example.authapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.authapp.entity.User;

public interface UserRepository
        extends JpaRepository<User, Long> {

    boolean existsByUsername(String username);
}