package com.example.onlinequiz.service;

import com.example.onlinequiz.model.User;
import com.example.onlinequiz.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    public static boolean validPassword(String password) {
        return password != null && password.length() >= 8
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    public boolean register(String username, String email, String password) {
        String normalized = normalizeEmail(email);
        if (users.findByEmail(normalized).isPresent()) {
            return false;
        }
        try {
            users.saveAndFlush(new User(username.strip(), normalized, encoder.encode(password), "USER"));
            return true;
        } catch (DataIntegrityViolationException ex) {
            if (users.findByEmail(normalized).isPresent()) {
                return false;
            }
            throw ex;
        }
    }

    public void createInitialAdmin(String email, String password) {
        if (email.isBlank() && password.isBlank()) {
            return;
        }
        String normalized = normalizeEmail(email);
        if (!normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || normalized.length() > 150
                || !validPassword(password)) {
            throw new IllegalStateException("Check QUIZ_ADMIN_EMAIL and QUIZ_ADMIN_PASSWORD.");
        }
        var existing = users.findByEmail(normalized);
        if (existing.isEmpty()) {
            users.save(new User("Әкімші", normalized, encoder.encode(password), "ADMIN"));
        } else if (!existing.get().getRole().equals("ADMIN")) {
            throw new IllegalStateException("The configured administrator email belongs to a regular user.");
        }
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        User user = users.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new UsernameNotFoundException("Email not registered"));
        return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
                .password(user.getPassword()).roles(user.getRole()).build();
    }
}
