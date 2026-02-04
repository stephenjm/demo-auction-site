package com.auction.service;

import com.auction.model.redis.Session;
import com.auction.repository.redis.SessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionService {
    
    private final SessionRepository sessionRepository;
    
    public Optional<Session> getSessionByToken(String token) {
        return sessionRepository.findByToken(token);
    }
    
    public Optional<Session> getSessionByUserId(String userId) {
        return sessionRepository.findByUserId(userId);
    }
    
    public void invalidateSession(String token) {
        log.info("Invalidating session");
        sessionRepository.deleteByToken(token);
    }
    
    public boolean isValidSession(String token) {
        return sessionRepository.findByToken(token).isPresent();
    }
}
