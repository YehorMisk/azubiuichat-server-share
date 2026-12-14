package com.example.AzubiUIchat_server.model;

import com.example.AzubiUIchat_server.repository.TokenRepository;
import com.example.AzubiUIchat_server.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class AuthFilter extends OncePerRequestFilter {

    private final TokenRepository tokenRepository;
    private final UserRepository userRepository;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.equals("/")
                || path.equals("/index.html")
                || path.equals("/chat.html")
                || path.equals("/favicon.ico")
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/h2-console");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();

        if (path.equals("/register") || path.equals("/login")) {
            chain.doFilter(request, response);
            return;
        }

        String token = null;
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            token = header.substring(7);
        } else if (path.equals("/messages/stream")) {
            token = request.getParameter("token");
        }

        User user = null;
        if (token != null) {
            user = tokenRepository.findById(token)
                    .flatMap(t -> userRepository.findByUsername(t.getUsername()))
                    .orElse(null);
        }

        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        request.setAttribute("currentUser", new CurrentUser(user.getUsername(), user.getPermission()));
        chain.doFilter(request, response);
    }
}