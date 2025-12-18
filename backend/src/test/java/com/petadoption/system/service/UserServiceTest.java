package com.petadoption.system.service;

import com.petadoption.system.dto.AuthRequest;
import com.petadoption.system.dto.AuthResponse;
import com.petadoption.system.dto.RegisterRequest;
import com.petadoption.system.exception.BadRequestException;
import com.petadoption.system.model.User;
import com.petadoption.system.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private RegisterRequest registerRequest;
    private AuthRequest authRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("John Doe");
        testUser.setEmail("john@test.com");
        testUser.setPassword("password123");
        testUser.setRole(User.Role.ADOPTER);
        testUser.setPhone("1234567890");
        testUser.setAddress("123 Main St");

        registerRequest = new RegisterRequest();
        registerRequest.setName("John Doe");
        registerRequest.setEmail("john@test.com");
        registerRequest.setPassword("password123");
        registerRequest.setPhone("1234567890");
        registerRequest.setAddress("123 Main St");
        registerRequest.setRole(User.Role.ADOPTER);

        authRequest = new AuthRequest();
        authRequest.setEmail("john@test.com");
        authRequest.setPassword("password123");
    }

    @Test
    void testRegister_Success() {
        // Arrange
        when(userRepository.existsByEmail("john@test.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        AuthResponse result = userService.register(registerRequest);

        // Assert
        assertNotNull(result);
        assertEquals("john@test.com", result.getEmail());
        assertEquals("John Doe", result.getName());
        verify(userRepository, times(1)).existsByEmail("john@test.com");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegister_EmailAlreadyExists() {
        // Arrange
        when(userRepository.existsByEmail("john@test.com")).thenReturn(true);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> {
            userService.register(registerRequest);
        });
        verify(userRepository, times(1)).existsByEmail("john@test.com");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLogin_Success() {
        // Arrange
        when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.of(testUser));

        // Act
        AuthResponse result = userService.login(authRequest);

        // Assert
        assertNotNull(result);
        assertEquals("john@test.com", result.getEmail());
        assertEquals("John Doe", result.getName());
        verify(userRepository, times(1)).findByEmail("john@test.com");
    }

    @Test
    void testLogin_InvalidEmail() {
        // Arrange
        when(userRepository.findByEmail("wrong@test.com")).thenReturn(Optional.empty());
        authRequest.setEmail("wrong@test.com");

        // Act & Assert
        assertThrows(BadRequestException.class, () -> {
            userService.login(authRequest);
        });
        verify(userRepository, times(1)).findByEmail("wrong@test.com");
    }

    @Test
    void testLogin_InvalidPassword() {
        // Arrange
        when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.of(testUser));
        authRequest.setPassword("wrongpassword");

        // Act & Assert
        assertThrows(BadRequestException.class, () -> {
            userService.login(authRequest);
        });
        verify(userRepository, times(1)).findByEmail("john@test.com");
    }

    @Test
    void testGetUserById_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // Act
        User result = userService.getUserById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getName());
        verify(userRepository, times(1)).findById(1L);
    }
}
