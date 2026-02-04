package com.auction.controller;

import com.auction.model.dto.ApiResponse;
import com.auction.model.entity.UserProfile;
import com.auction.repository.mongodb.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserProfileRepository userProfileRepository;
    
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfile>> getCurrentUser(Authentication authentication) {
        log.info("Get current user request: {}", authentication.getName());
        UserProfile user = userProfileRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(ApiResponse.success(user));
    }
    
    @GetMapping("/{username}")
    public ResponseEntity<ApiResponse<UserProfile>> getUserByUsername(@PathVariable String username) {
        log.info("Get user by username: {}", username);
        UserProfile user = userProfileRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(ApiResponse.success(user));
    }
}
