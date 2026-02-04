package com.auction.repository.redis;

import com.auction.model.redis.Session;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SessionRepository extends CrudRepository<Session, String> {
    
    Optional<Session> findByToken(String token);
    
    Optional<Session> findByUserId(String userId);
    
    void deleteByToken(String token);
}
