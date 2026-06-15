package com.example.innowisefourthprojectonspring.service;

import com.example.innowisefourthprojectonspring.dto.RegisterRequest;
import com.example.innowisefourthprojectonspring.entity.Role;
import com.example.innowisefourthprojectonspring.entity.User;
import com.example.innowisefourthprojectonspring.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public boolean existsByLogin(String login) {
        return userRepository.existsByLogin(login);
    }

    public User register(RegisterRequest request) {
        log.info("Registering new user with login={}", request.getLogin());

        User user = User.builder()
                .login(request.getLogin())
                .name(request.getName())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .build();

        User savedUser = userRepository.save(user);

        log.info("User registered successfully: id={}, login={}, role={}",
                savedUser.getId(),
                savedUser.getLogin(),
                savedUser.getRole());

        return savedUser;
    }
}