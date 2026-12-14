package com.example.AzubiUIchat_server.controller;

import com.example.AzubiUIchat_server.model.AuthenticationData;
import com.example.AzubiUIchat_server.model.LoginResponse;
import com.example.AzubiUIchat_server.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody AuthenticationData data) {
        authService.register(data);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody AuthenticationData data) {
        return new LoginResponse(authService.login(data.getUsername(), data.getPassword()));
    }
}