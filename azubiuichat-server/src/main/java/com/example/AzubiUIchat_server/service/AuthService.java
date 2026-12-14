package com.example.AzubiUIchat_server.service;

import com.example.AzubiUIchat_server.model.AuthenticationData;
import com.example.AzubiUIchat_server.model.Permission;
import com.example.AzubiUIchat_server.model.User;
import com.example.AzubiUIchat_server.repository.TokenRepository;
import com.example.AzubiUIchat_server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.example.AzubiUIchat_server.model.Token;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenRepository tokenRepository;

    public void register(AuthenticationData data) {
        if (userRepository.existsByUsername(data.getUsername())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account existiert bereits");
        }

        Permission permission = userRepository.count() == 0
                ? Permission.MODERATE
                : Permission.WRITE;

        User user = new User();
        user.setUsername(data.getUsername());
        user.setPasswordHash(passwordEncoder.encode(data.getPassword()));
        user.setPermission(permission);

        try {
            userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account existiert bereits");
        }
    }

    public String login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        String token = UUID.randomUUID().toString();
        tokenRepository.save(new Token(token, username));
        return token;
    }
}