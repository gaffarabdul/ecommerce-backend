package com.ga.ecommercebe.security;

import com.ga.ecommercebe.model.User;
import com.ga.ecommercebe.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
@Slf4j
public class CustomTokenAuthenticationFilter extends OncePerRequestFilter {

    private final UserService userService;

    public CustomTokenAuthenticationFilter(UserService userService) {
        this.userService = userService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        log.debug("CustomTokenAuthenticationFilter: Processing request to {}", request.getRequestURI());
        
        String authHeader = request.getHeader("Authorization");
        log.debug("CustomTokenAuthenticationFilter: Authorization header = {}", authHeader != null ? "Bearer ***" : "null");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            log.debug("CustomTokenAuthenticationFilter: Extracted token length = {}", token.length());
            
            try {
                User user = userService.validateToken(token);
                if (user != null) {
                    log.debug("CustomTokenAuthenticationFilter: Token valid for user {}", user.getEmail());
                    Authentication authentication = new UsernamePasswordAuthenticationToken(
                            user.getEmail(),
                            null,
                            Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
                    );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    log.debug("CustomTokenAuthenticationFilter: Token validation returned null user");
                }
            } catch (Exception e) {
                // Invalid token, continue without authentication
                log.debug("CustomTokenAuthenticationFilter: Invalid token: {}", e.getMessage());
            }
        } else {
            log.debug("CustomTokenAuthenticationFilter: No Bearer token found");
        }
        
        filterChain.doFilter(request, response);
    }
}
