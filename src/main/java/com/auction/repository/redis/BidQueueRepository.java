package com.auction.repository.redis;

import com.auction.model.redis.BidQueue;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Set;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class BidQueueRepository {
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    
    private static final String BID_QUEUE_PREFIX = "bid:queue:";
    
    public void addBid(BidQueue bid) {
        String key = BID_QUEUE_PREFIX + bid.getAuctionId();
        redisTemplate.opsForZSet().add(key, bid, bid.getScore());
    }
    
    public Set<BidQueue> getBidsByAuction(String auctionId) {
        String key = BID_QUEUE_PREFIX + auctionId;
        Set<Object> bids = redisTemplate.opsForZSet().reverseRange(key, 0, -1);
        if (bids == null) {
            return Set.of();
        }
        return bids.stream()
                .map(obj -> objectMapper.convertValue(obj, BidQueue.class))
                .collect(Collectors.toSet());
    }
    
    public BidQueue getHighestBid(String auctionId) {
        String key = BID_QUEUE_PREFIX + auctionId;
        Set<Object> bids = redisTemplate.opsForZSet().reverseRange(key, 0, 0);
        if (bids == null || bids.isEmpty()) {
            return null;
        }
        return objectMapper.convertValue(bids.iterator().next(), BidQueue.class);
    }
    
    public Long getBidCount(String auctionId) {
        String key = BID_QUEUE_PREFIX + auctionId;
        return redisTemplate.opsForZSet().size(key);
    }
}
