package com.auction.model.redis;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidQueue {
    
    private String auctionId;
    private String userId;
    private String username;
    private BigDecimal amount;
    private LocalDateTime timestamp;
    private Double score; // Used for sorting in Redis Sorted Set
}
