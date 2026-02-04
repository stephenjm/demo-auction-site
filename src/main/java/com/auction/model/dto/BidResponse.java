package com.auction.model.dto;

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
public class BidResponse {
    
    private String bidId;
    private String auctionId;
    private String userId;
    private String username;
    private BigDecimal amount;
    private LocalDateTime timestamp;
    private Boolean accepted;
    private String message;
}
