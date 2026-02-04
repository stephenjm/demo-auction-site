package com.auction.service;

import com.auction.exception.UserAlreadyExistsException;
import com.auction.model.dto.AuthResponse;
import com.auction.model.dto.LoginRequest;
import com.auction.model.dto.RegisterRequest;
import com.auction.model.entity.UserProfile;
import com.auction.model.redis.Session;
import com.auction.repository.mongodb.UserProfileRepository;
import com.auction.repository.redis.SessionRepository;
import com.auction.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserProfileRepository userProfileRepository;
    private final SessionRepository sessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getUsername());
        
        if (userProfileRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already exists: " + request.getUsername());
        }
        
        if (userProfileRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered: " + request.getEmail());
        }
        
        UserProfile user = UserProfile.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .rating(0.0)
                .totalRatings(0)
                .roles(Set.of("USER"))
                .createdAt(LocalDateTime.now())
                .active(true)
                .build();
        
        userProfileRepository.save(user);
        
        String token = jwtTokenProvider.generateToken(user.getUsername());
        
        // Create session in Redis
        Session session = Session.builder()
                .id(UUID.randomUUID().toString())
                .userId(user.getId())
                .username(user.getUsername())
                .roles(user.getRoles())
                .token(token)
                .createdAt(LocalDateTime.now())
                .ttl(86400L) // 24 hours
                .build();
        sessionRepository.save(session);
        
        log.info("User registered successfully: {}", user.getUsername());
        
        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles())
                .build();
    }
    
    public AuthResponse login(LoginRequest request) {
        log.info("User login attempt: {}", request.getUsername());
        
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        
        String token = jwtTokenProvider.generateToken(authentication);
        
        UserProfile user = userProfileRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Update last login
        user.setLastLoginAt(LocalDateTime.now());
        userProfileRepository.save(user);
        
        // Create session in Redis
        Session session = Session.builder()
                .id(UUID.randomUUID().toString())
                .userId(user.getId())
                .username(user.getUsername())
                .roles(user.getRoles())
                .token(token)
                .createdAt(LocalDateTime.now())
                .ttl(86400L) // 24 hours
                .build();
        sessionRepository.save(session);
        
        log.info("User logged in successfully: {}", user.getUsername());
        
        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles())
                .build();
    }
    
    public void logout(String token) {
        log.info("User logout");
        sessionRepository.deleteByToken(token);
    }
}
