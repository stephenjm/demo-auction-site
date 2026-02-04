package com.auction.service;

import com.auction.model.redis.BidQueue;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RealtimeService {
    
    private final SimpMessagingTemplate messagingTemplate;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    
    private static final String BID_UPDATE_TOPIC = "/topic/auction/";
    private static final String REDIS_BID_CHANNEL = "auction:bids";
    
    public void broadcastBidUpdate(BidQueue bid) {
        log.info("Broadcasting bid update for auction: {}", bid.getAuctionId());
        
        try {
            // Send via WebSocket to all connected clients
            messagingTemplate.convertAndSend(
                    BID_UPDATE_TOPIC + bid.getAuctionId(),
                    bid
            );
            
            // Publish to Redis Pub/Sub for scaling across instances
            String bidJson = objectMapper.writeValueAsString(bid);
            redisTemplate.convertAndSend(REDIS_BID_CHANNEL, bidJson);
            
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize bid update", e);
        }
    }
    
    public void broadcastAuctionClosure(String auctionId, String winnerId, String winnerUsername) {
        log.info("Broadcasting auction closure: {} with winner: {}", auctionId, winnerUsername);
        
        String message = String.format("Auction closed. Winner: %s", winnerUsername);
        messagingTemplate.convertAndSend(
                BID_UPDATE_TOPIC + auctionId,
                message
        );
    }
}
