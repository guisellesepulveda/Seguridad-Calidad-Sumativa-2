package com.duoc.backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void testRegisterUser_Success() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("testuser");
        request.setEmail("test@test.com");
        request.setPassword("password123");

        Mockito.when(userRepository.existsByUsername("testuser")).thenReturn(false);
        Mockito.when(userRepository.existsByEmail("test@test.com")).thenReturn(false);
        Mockito.when(passwordEncoder.encode(anyString())).thenReturn("hashed_password");
        
        User savedUser = new User();
        savedUser.setUsername("testuser");
        savedUser.setEmail("test@test.com");
        Mockito.when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = userService.registerUser(request);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        Mockito.verify(userRepository).save(any(User.class));
    }

    @Test
    void testRegisterUser_UsernameExists() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("testuser");
        request.setEmail("test@test.com");
        request.setPassword("password");

        Mockito.when(userRepository.existsByUsername("testuser")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser(request);
        });
    }

    @Test
    void testAuthenticate_Success_Hashed() {
        User user = new User();
        user.setUsername("testuser");
        // valid bcrypt pattern for the mock to classify it as hashed
        user.setPassword("$2a$10$12345678901234567890123456789012345678901234567890123"); 

        Mockito.when(userRepository.findByUsername("testuser")).thenReturn(user);
        Mockito.when(passwordEncoder.matches("rawpassword", user.getPassword())).thenReturn(true);

        boolean result = userService.authenticate("testuser", "rawpassword");

        assertTrue(result);
    }

    @Test
    void testMigratePlainTextPasswords() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("plaintextpassword");

        Mockito.when(userRepository.findAll()).thenReturn(Collections.singletonList(user));
        Mockito.when(passwordEncoder.encode("plaintextpassword")).thenReturn("hashed_password");

        int count = userService.migratePlainTextPasswords();

        assertEquals(1, count);
        Mockito.verify(userRepository).save(user);
    }

    @Test
    void testAuthenticate_UserNotFound() {
        Mockito.when(userRepository.findByUsername("nonexistent")).thenReturn(null);

        boolean result = userService.authenticate("nonexistent", "password");

        assertFalse(result);
    }

    @Test
    void testAuthenticate_PlainTextMatch() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("plainpassword");

        Mockito.when(userRepository.findByUsername("testuser")).thenReturn(user);
        Mockito.when(passwordEncoder.encode("plainpassword")).thenReturn("hashed");
        Mockito.when(userRepository.save(any(User.class))).thenReturn(user);

        boolean result = userService.authenticate("testuser", "plainpassword");

        assertTrue(result);
    }

    @Test
    void testAuthenticate_PlainTextNoMatch() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("correctpassword");

        Mockito.when(userRepository.findByUsername("testuser")).thenReturn(user);

        boolean result = userService.authenticate("testuser", "wrongpassword");

        assertFalse(result);
    }

    @Test
    void testRegisterUser_EmailExists() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("newuser");
        request.setEmail("existing@test.com");
        request.setPassword("password");

        Mockito.when(userRepository.existsByUsername("newuser")).thenReturn(false);
        Mockito.when(userRepository.existsByEmail("existing@test.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.registerUser(request));
    }

    @Test
    void testRegisterUser_NullRequest() {
        assertThrows(IllegalArgumentException.class, () -> userService.registerUser(null));
    }

    @Test
    void testMigratePlainTextPasswords_SkipsHashed() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("$2a$10$12345678901234567890123456789012345678901234567890123");

        Mockito.when(userRepository.findAll()).thenReturn(Collections.singletonList(user));

        int count = userService.migratePlainTextPasswords();

        assertEquals(0, count);
        Mockito.verify(userRepository, Mockito.never()).save(any(User.class));
    }
}