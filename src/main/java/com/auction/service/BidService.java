package com.auction.service;

import com.auction.exception.InvalidBidException;
import com.auction.model.dto.BidResponse;
import com.auction.model.dto.PlaceBidRequest;
import com.auction.model.entity.Auction;
import com.auction.model.entity.AuditLog;
import com.auction.model.entity.Transaction;
import com.auction.model.redis.BidQueue;
import com.auction.repository.postgres.AuditRepository;
import com.auction.repository.postgres.TransactionRepository;
import com.auction.repository.redis.BidQueueRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BidService {
    
    private final AuctionService auctionService;
    private final BidQueueRepository bidQueueRepository;
    private final TransactionRepository transactionRepository;
    private final AuditRepository auditRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RealtimeService realtimeService;
    private final ObjectMapper objectMapper;
    
    private static final String AUCTION_KEY_PREFIX = "auction:";
    private static final String BID_QUEUE_PREFIX = "bid:queue:";
    
    // Lua script for atomic bid validation and acceptance
    private static final String BID_LUA_SCRIPT = 
        "local auctionKey = KEYS[1]\n" +
        "local bidQueueKey = KEYS[2]\n" +
        "local bidAmount = tonumber(ARGV[1])\n" +
        "local currentTime = tonumber(ARGV[2])\n" +
        "local endTime = tonumber(ARGV[3])\n" +
        "local bidData = ARGV[4]\n" +
        "local gracePeriod = tonumber(ARGV[5])\n" +
        "\n" +
        "-- Check if auction has ended (with grace period)\n" +
        "if currentTime > (endTime + gracePeriod) then\n" +
        "    return {0, 'Auction has ended'}\n" +
        "end\n" +
        "\n" +
        "-- Get current highest bid\n" +
        "local currentBid = redis.call('GET', auctionKey)\n" +
        "if currentBid == false then\n" +
        "    currentBid = '0'\n" +
        "end\n" +
        "\n" +
        "-- Validate bid amount\n" +
        "if bidAmount <= tonumber(currentBid) then\n" +
        "    return {0, 'Bid must be higher than current bid'}\n" +
        "end\n" +
        "\n" +
        "-- Update current bid\n" +
        "redis.call('SET', auctionKey, tostring(bidAmount))\n" +
        "\n" +
        "-- Add to sorted set (bid queue) with timestamp as score\n" +
        "redis.call('ZADD', bidQueueKey, currentTime, bidData)\n" +
        "\n" +
        "-- Publish to pub/sub channel\n" +
        "redis.call('PUBLISH', 'auction:bids', bidData)\n" +
        "\n" +
        "return {1, 'Bid accepted'}\n";
    
    public BidResponse placeBid(PlaceBidRequest request, String username, String userId) {
        log.info("Processing bid for auction: {} by user: {}", request.getAuctionId(), username);
        
        // Get auction details
        Auction auction = auctionService.getAuction(request.getAuctionId());
        
        // Validate auction status
        if (auction.getStatus() != Auction.AuctionStatus.ACTIVE) {
            throw new InvalidBidException("Auction is not active");
        }
        
        // Check if user is the seller
        if (auction.getSeller().getUserId().equals(userId)) {
            throw new InvalidBidException("Seller cannot bid on their own auction");
        }
        
        // Create bid data
        LocalDateTime now = LocalDateTime.now();
        long currentTimeMs = now.toInstant(ZoneOffset.UTC).toEpochMilli();
        long endTimeMs = auction.getEndTime().toInstant(ZoneOffset.UTC).toEpochMilli();
        
        BidQueue bid = BidQueue.builder()
                .auctionId(request.getAuctionId())
                .userId(userId)
                .username(username)
                .amount(request.getAmount())
                .timestamp(now)
                .score((double) currentTimeMs)
                .build();
        
        // Execute atomic Lua script
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptText(BID_LUA_SCRIPT);
        script.setResultType(Long.class);
        
        String auctionKey = AUCTION_KEY_PREFIX + request.getAuctionId();
        String bidQueueKey = BID_QUEUE_PREFIX + request.getAuctionId();
        
        String bidJson;
        try {
            bidJson = objectMapper.writeValueAsString(bid);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize bid", e);
        }
        
        Long result = redisTemplate.execute(
                script,
                Arrays.asList(auctionKey, bidQueueKey),
                request.getAmount().toString(),
                String.valueOf(currentTimeMs),
                String.valueOf(endTimeMs),
                bidJson,
                "100" // Grace period in milliseconds
        );
        
        boolean accepted = result != null && result == 1;
        
        if (accepted) {
            // Asynchronously update MongoDB
            auctionService.updateAuctionBid(request.getAuctionId(), request.getAmount());
            
            // Asynchronously save to PostgreSQL for audit
            saveTransaction(request.getAuctionId(), userId, auction.getSeller().getUserId(), 
                    request.getAmount(), Transaction.TransactionType.BID);
            
            saveAuditLog("AUCTION", request.getAuctionId(), "BID_PLACED", userId, 
                    "Bid placed: " + request.getAmount());
            
            // Broadcast via WebSocket
            realtimeService.broadcastBidUpdate(bid);
            
            log.info("Bid accepted for auction: {}", request.getAuctionId());
        } else {
            log.warn("Bid rejected for auction: {}", request.getAuctionId());
        }
        
        return BidResponse.builder()
                .bidId(UUID.randomUUID().toString())
                .auctionId(request.getAuctionId())
                .userId(userId)
                .username(username)
                .amount(request.getAmount())
                .timestamp(now)
                .accepted(accepted)
                .message(accepted ? "Bid placed successfully" : "Bid rejected")
                .build();
    }
    
    private void saveTransaction(String auctionId, String userId, String sellerId, 
                                 BigDecimal amount, Transaction.TransactionType type) {
        Transaction transaction = Transaction.builder()
                .auctionId(auctionId)
                .userId(userId)
                .sellerId(sellerId)
                .amount(amount)
                .type(type)
                .status(Transaction.TransactionStatus.COMPLETED)
                .timestamp(LocalDateTime.now())
                .build();
        
        transactionRepository.save(transaction);
    }
    
    private void saveAuditLog(String entityType, String entityId, String action, 
                             String userId, String details) {
        AuditLog auditLog = AuditLog.builder()
                .entityType(entityType)
                .entityId(entityId)
                .action(action)
                .userId(userId)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();
        
        auditRepository.save(auditLog);
    }
    
    public BidQueue getHighestBid(String auctionId) {
        return bidQueueRepository.getHighestBid(auctionId);
    }
}
