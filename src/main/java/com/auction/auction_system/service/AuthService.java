package com.auction.auction_system.service;

import com.auction.auction_system.dto.AuthResponse;
import com.auction.auction_system.dto.RegisterRequest;
import com.auction.auction_system.entity.Role;
import com.auction.auction_system.entity.User;
import com.auction.auction_system.exception.DuplicateEmailException;
import com.auction.auction_system.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.auction.auction_system.dto.LoginRequest;
import java.util.Locale;
import com.auction.auction_system.exception.InvalidCredentialsException;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // User Registration
    public AuthResponse registerUser(RegisterRequest request) {

        // 1. Normalize email
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        // 2. Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException("Email is already registered");
        }

        // 3. Validate role
        Role role = request.role();

        if (role == null) {
            throw new RuntimeException(
                    "Invalid role. Choose BUYER or SELLER"
            );
        }

        // 4. Hash password
        String hashedPassword =
                passwordEncoder.encode(request.password());

        // 5. Create User entity
        User user = User.builder()
                .name(request.name().trim())
                .email(email)
                .password(hashedPassword)
                .role(role)
                .build();

        // 6. Save user in database
        User savedUser = userRepository.save(user);

        // 7. Return response
        return new AuthResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                "Registration successful"
        );
    }
    // User Login
    // User Login
    public AuthResponse loginUser(LoginRequest request) {

        // 1. Normalize email
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        // 2. Find user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new InvalidCredentialsException(
                                "Invalid email or password"
                        )
                );

        // 3. Verify password
        boolean passwordMatches = passwordEncoder.matches(
                request.password(),
                user.getPassword()
        );

        if (!passwordMatches) {
            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        // 4. Return login response
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                "Login successful"
        );
    }
}