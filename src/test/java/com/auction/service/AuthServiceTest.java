package com.auction.service;

import com.auction.model.dto.AuthResponse;
import com.auction.model.dto.LoginRequest;
import com.auction.model.dto.RegisterRequest;
import com.auction.model.entity.UserProfile;
import com.auction.repository.mongodb.UserProfileRepository;
import com.auction.repository.redis.SessionRepository;
import com.auction.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    
    @Mock
    private UserProfileRepository userProfileRepository;
    
    @Mock
    private SessionRepository sessionRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    
    @Mock
    private AuthenticationManager authenticationManager;
    
    @InjectMocks
    private AuthService authService;
    
    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private UserProfile testUser;
    
    @BeforeEach
    void setUp() {
        registerRequest = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .firstName("Test")
                .lastName("User")
                .build();
        
        loginRequest = LoginRequest.builder()
                .username("testuser")
                .password("password123")
                .build();
        
        testUser = UserProfile.builder()
                .id("user123")
                .username("testuser")
                .email("test@example.com")
                .passwordHash("hashedpassword")
                .rating(0.0)
                .totalRatings(0)
                .roles(Set.of("USER"))
                .createdAt(LocalDateTime.now())
                .active(true)
                .build();
    }
    
    @Test
    void testRegister_Success() {
        // Arrange
        when(userProfileRepository.existsByUsername(anyString())).thenReturn(false);
        when(userProfileRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedpassword");
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUser);
        when(jwtTokenProvider.generateToken(anyString())).thenReturn("jwt-token");
        
        // Act
        AuthResponse response = authService.register(registerRequest);
        
        // Assert
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("testuser", response.getUsername());
        assertEquals("test@example.com", response.getEmail());
        
        verify(userProfileRepository).save(any(UserProfile.class));
        verify(sessionRepository).save(any());
    }
    
    @Test
    void testRegister_UsernameExists() {
        // Arrange
        when(userProfileRepository.existsByUsername(anyString())).thenReturn(true);
        
        // Act & Assert
        assertThrows(com.auction.exception.UserAlreadyExistsException.class, () -> {
            authService.register(registerRequest);
        });
        
        verify(userProfileRepository, never()).save(any());
    }
    
    @Test
    void testRegister_EmailExists() {
        // Arrange
        when(userProfileRepository.existsByUsername(anyString())).thenReturn(false);
        when(userProfileRepository.existsByEmail(anyString())).thenReturn(true);
        
        // Act & Assert
        assertThrows(com.auction.exception.UserAlreadyExistsException.class, () -> {
            authService.register(registerRequest);
        });
        
        verify(userProfileRepository, never()).save(any());
    }
    
    @Test
    void testLogin_Success() {
        // Arrange
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtTokenProvider.generateToken(any(Authentication.class))).thenReturn("jwt-token");
        when(userProfileRepository.findByUsername(anyString())).thenReturn(Optional.of(testUser));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUser);
        
        // Act
        AuthResponse response = authService.login(loginRequest);
        
        // Assert
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("testuser", response.getUsername());
        
        verify(sessionRepository).save(any());
        verify(userProfileRepository).save(any(UserProfile.class));
    }
}
