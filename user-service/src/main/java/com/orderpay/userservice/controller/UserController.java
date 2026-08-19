package com.orderpay.userservice.controller;

import com.orderpay.userservice.dto.LoginRequest;
import com.orderpay.userservice.dto.LoginResponse;
import com.orderpay.userservice.dto.UserRequest;
import com.orderpay.userservice.dto.UserResponse;
import com.orderpay.userservice.entity.User;
import com.orderpay.userservice.enums.UserRole;
import com.orderpay.userservice.enums.UserStatus;
import com.orderpay.userservice.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // =========================
    // LOGIN
    // =========================

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request) {

        String token =
                userService.authenticate(
                        request.getEmail(),
                        request.getPassword()
                );

        LoginResponse response =
                new LoginResponse(
                        token,
                        "Bearer"
                );

        return ResponseEntity.ok(response);
    }

    // =========================
    // CREATE USER
    // =========================

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody UserRequest request) {

        User savedUser =
                userService.createUser(request);

        return new ResponseEntity<>(
                mapToResponse(savedUser),
                HttpStatus.CREATED
        );
    }

    // =========================
    // GET ALL USERS
    // =========================

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        List<UserResponse> responses =
                userService.getAllUsers()
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // =========================
    // GET USER BY ID
    // =========================

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id) {

        User user =
                userService.getUserById(id);

        return ResponseEntity.ok(
                mapToResponse(user)
        );
    }

    // =========================
    // GET USER BY EMAIL
    // =========================

    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponse> getUserByEmail(
            @PathVariable String email) {

        User user =
                userService.getUserByEmail(email);

        return ResponseEntity.ok(
                mapToResponse(user)
        );
    }

    // =========================
    // GET USERS BY ROLE
    // =========================

    @GetMapping("/role/{role}")
    public ResponseEntity<List<UserResponse>> getUsersByRole(
            @PathVariable UserRole role) {

        List<UserResponse> responses =
                userService.getUsersByRole(role)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // =========================
    // GET USERS BY STATUS
    // =========================

    @GetMapping("/status/{status}")
    public ResponseEntity<List<UserResponse>> getUsersByStatus(
            @PathVariable UserStatus status) {

        List<UserResponse> responses =
                userService.getUsersByStatus(status)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // =========================
    // UPDATE USER
    // =========================

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request) {

        User updatedUser =
                userService.updateUser(
                        id,
                        request
                );

        return ResponseEntity.ok(
                mapToResponse(updatedUser)
        );
    }

    // =========================
    // DELETE USER
    // =========================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id) {

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }

    // =========================
    // ENTITY → RESPONSE
    // =========================

    private UserResponse mapToResponse(User user) {

        UserResponse response =
                new UserResponse();

        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());

        return response;
    }
}