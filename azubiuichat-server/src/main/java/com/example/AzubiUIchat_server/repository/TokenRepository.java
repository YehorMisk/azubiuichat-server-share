package com.example.AzubiUIchat_server.repository;

import com.example.AzubiUIchat_server.model.Token;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenRepository extends JpaRepository<Token, String> {}