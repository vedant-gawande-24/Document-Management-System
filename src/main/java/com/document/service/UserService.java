package com.document.service;

import com.document.model.User;
import com.document.repository.UserRepository;
import com.document.util.UserRole;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User getByEmailOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }

    public User getByIdOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public User register(String name, String email, String rawPassword, UserRole role) {
        if (userRepository.existsByEmail(email.trim().toLowerCase())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        User user = new User(
                email.trim().toLowerCase(),
                passwordEncoder.encode(rawPassword),
                name.trim(),
                role == null ? UserRole.VIEWER : role
        );
        return userRepository.save(user);
    }

    @Transactional
    public User updateRole(Long userId, UserRole role) {
        User user = getByIdOrThrow(userId);
        user.setRole(role);
        return userRepository.save(user);
    }
}
