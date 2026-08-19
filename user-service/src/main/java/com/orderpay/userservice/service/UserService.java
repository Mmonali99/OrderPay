package com.orderpay.userservice.service;

import com.orderpay.userservice.dto.UserRequest;
import com.orderpay.userservice.entity.User;
import com.orderpay.userservice.exception.UserNotFoundException;
import com.orderpay.userservice.repository.UserRepository;
import com.orderpay.userservice.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // =========================
    // CREATE USER
    // =========================

    public User createUser(UserRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {

            throw new IllegalArgumentException(
                    "User already exists with email: "
                            + request.getEmail()
            );
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        user.setRole(request.getRole());
        user.setStatus(request.getStatus());

        return userRepository.save(user);
    }

    // =========================
    // LOGIN
    // =========================

    public String authenticate(
            String email,
            String password) {

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid email or password"
                                ));

        if (!passwordEncoder.matches(
                password,
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password"
            );
        }

        return jwtService.generateToken(
                user.getEmail(),
                user.getId()
        );
    }

    // =========================
    // GET ALL
    // =========================

    public List<User> getAllUsers() {

        return userRepository.findAll();
    }

    // =========================
    // GET BY ID
    // =========================

    public User getUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(id));
    }

    // =========================
    // GET BY EMAIL
    // =========================

    public User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found with email: "
                                        + email
                        ));
    }

    // =========================
    // GET BY ROLE
    // =========================

    public List<User> getUsersByRole(
            com.orderpay.userservice.enums.UserRole role) {

        return userRepository.findByRole(role);
    }

    // =========================
    // GET BY STATUS
    // =========================

    public List<User> getUsersByStatus(
            com.orderpay.userservice.enums.UserStatus status) {

        return userRepository.findByStatus(status);
    }

    // =========================
    // UPDATE USER
    // =========================

    public User updateUser(
            Long id,
            UserRequest request) {

        User user =
                userRepository.findById(id)
                        .orElseThrow(() ->
                                new UserNotFoundException(id));

        if (!user.getEmail().equals(request.getEmail())
                && userRepository.existsByEmail(
                request.getEmail())) {

            throw new IllegalArgumentException(
                    "User already exists with email: "
                            + request.getEmail()
            );
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        if (request.getPassword() != null
                && !request.getPassword().isBlank()) {

            user.setPassword(
                    passwordEncoder.encode(
                            request.getPassword()
                    )
            );
        }

        user.setRole(request.getRole());
        user.setStatus(request.getStatus());

        return userRepository.save(user);
    }

    // =========================
    // DELETE USER
    // =========================

    public void deleteUser(Long id) {

        User user =
                userRepository.findById(id)
                        .orElseThrow(() ->
                                new UserNotFoundException(id));

        userRepository.delete(user);
    }
}