package com.orderpay.userservice.repository;

import com.orderpay.userservice.entity.User;
import com.orderpay.userservice.enums.UserRole;
import com.orderpay.userservice.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByRole(UserRole role);

    List<User> findByStatus(UserStatus status);

    boolean existsByEmail(String email);
}