package com.auction.auction_system.service;

import com.auction.auction_system.dto.AuthResponse;
import com.auction.auction_system.dto.LoginRequest;
import com.auction.auction_system.dto.RegisterRequest;
import com.auction.auction_system.entity.Role;
import com.auction.auction_system.entity.User;
import com.auction.auction_system.exception.InvalidCredentialsException;
import com.auction.auction_system.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    private BCryptPasswordEncoder passwordEncoder;

    private User user;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();

        user = User.builder()
                .id(1L)
                .name("Rahul")
                .email("rahul@gmail.com")
                .password(passwordEncoder.encode("Rahul@123"))
                .role(Role.BUYER)
                .build();
    }

    // 1. Successful registration
    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = new RegisterRequest(
                "Rahul",
                " Rahul@Gmail.com ",
                "Rahul@123",
                Role.BUYER
        );

        when(userRepository.existsByEmail("rahul@gmail.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User savedUser = invocation.getArgument(0);
                    savedUser.setId(1L);
                    return savedUser;
                });

        AuthResponse response = authService.registerUser(request);

        assertNotNull(response);

        verify(userRepository).existsByEmail("rahul@gmail.com");
        verify(userRepository).save(any(User.class));
    }

    // 2. Duplicate email registration
    @Test
    void shouldRejectDuplicateEmailRegistration() {

        RegisterRequest request = new RegisterRequest(
                "Rahul",
                "rahul@gmail.com",
                "Rahul@123",
                Role.BUYER
        );

        when(userRepository.existsByEmail("rahul@gmail.com"))
                .thenReturn(true);

        assertThrows(
                RuntimeException.class,
                () -> authService.registerUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    // 3. Password should be encrypted during registration
    @Test
    void shouldEncryptPasswordDuringRegistration() {

        RegisterRequest request = new RegisterRequest(
                "Rahul",
                "rahul@gmail.com",
                "Rahul@123",
                Role.BUYER
        );

        when(userRepository.existsByEmail("rahul@gmail.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        authService.registerUser(request);

        verify(userRepository).save(argThat(savedUser ->
                !savedUser.getPassword().equals("Rahul@123")
                        && passwordEncoder.matches(
                        "Rahul@123",
                        savedUser.getPassword()
                )
        ));
    }

    // 4. Successful login
    @Test
    void shouldLoginUserSuccessfully() {

        LoginRequest request = new LoginRequest(
                " Rahul@Gmail.com ",
                "Rahul@123"
        );

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(java.util.Optional.of(user));

        AuthResponse response = authService.loginUser(request);

        assertNotNull(response);

        verify(userRepository).findByEmail("rahul@gmail.com");
    }

    // 5. Invalid password
    @Test
    void shouldRejectLoginWithInvalidPassword() {

        LoginRequest request = new LoginRequest(
                "rahul@gmail.com",
                "WrongPassword"
        );

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(java.util.Optional.of(user));

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.loginUser(request)
        );
    }

    // 6. User does not exist
    @Test
    void shouldRejectLoginWhenUserDoesNotExist() {

        LoginRequest request = new LoginRequest(
                "unknown@gmail.com",
                "Password@123"
        );

        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.loginUser(request)
        );
    }

    // 7. Null role during registration
    @Test
    void shouldRejectRegistrationWithNullRole() {

        RegisterRequest request = new RegisterRequest(
                "Rahul",
                "rahul@gmail.com",
                "Rahul@123",
                null
        );

        when(userRepository.existsByEmail("rahul@gmail.com"))
                .thenReturn(false);

        assertThrows(
                RuntimeException.class,
                () -> authService.registerUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }
}