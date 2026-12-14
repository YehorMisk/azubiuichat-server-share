package com.example.AzubiUIchat_server.service;

import com.example.AzubiUIchat_server.model.Permission;
import com.example.AzubiUIchat_server.model.User;
import com.example.AzubiUIchat_server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final UserRepository userRepository;

    public Permission getPermission(String username) {
        return findUser(username).getPermission();
    }

    public void setPermission(String username, Permission newLevel) {
        User user = findUser(username);
        user.setPermission(newLevel);
        userRepository.save(user);
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}