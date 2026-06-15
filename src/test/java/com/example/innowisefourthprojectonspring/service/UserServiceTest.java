package com.example.innowisefourthprojectonspring.service;

import com.example.innowisefourthprojectonspring.dto.RegisterRequest;
import com.example.innowisefourthprojectonspring.entity.Role;
import com.example.innowisefourthprojectonspring.entity.User;
import com.example.innowisefourthprojectonspring.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void existsByLoginShouldReturnTrueWhenUserExists() {
        when(userRepository.existsByLogin("user")).thenReturn(true);

        boolean result = userService.existsByLogin("user");

        assertTrue(result);

        verify(userRepository).existsByLogin("user");
    }

    @Test
    void existsByLoginShouldReturnFalseWhenUserDoesNotExist() {
        when(userRepository.existsByLogin("unknown")).thenReturn(false);

        boolean result = userService.existsByLogin("unknown");

        assertFalse(result);

        verify(userRepository).existsByLogin("unknown");
    }

    @Test
    void registerShouldCreateUserWithEncodedPasswordAndUserRole() {
        RegisterRequest request = new RegisterRequest();
        request.setLogin("new_user");
        request.setName("New User");
        request.setPassword("password");
        request.setConfirmPassword("password");

        when(passwordEncoder.encode("password")).thenReturn("encoded-password");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        User result = userService.register(request);

        assertEquals(1L, result.getId());
        assertEquals("new_user", result.getLogin());
        assertEquals("New User", result.getName());
        assertEquals("encoded-password", result.getPassword());
        assertEquals(Role.USER, result.getRole());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertEquals("new_user", savedUser.getLogin());
        assertEquals("New User", savedUser.getName());
        assertEquals("encoded-password", savedUser.getPassword());
        assertEquals(Role.USER, savedUser.getRole());

        verify(passwordEncoder).encode("password");
    }
}