package com.auction.model.redis;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@RedisHash("Session")
public class Session {
    
    @Id
    private String id;
    
    private String userId;
    private String username;
    private Set<String> roles;
    private String token;
    private LocalDateTime createdAt;
    
    @TimeToLive
    private Long ttl; // Time to live in seconds
}
