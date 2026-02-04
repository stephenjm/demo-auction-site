package com.auction.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "auctions")
public class Auction {
    
    @Id
    private String id;
    
    private String title;
    private String description;
    private List<String> images;
    
    @Indexed
    private String category;
    
    private BigDecimal startPrice;
    private BigDecimal currentBid;
    private Integer bidCount;
    
    private SellerInfo seller;
    
    @Indexed
    private String currentOwner;
    
    private String winner;
    
    private LocalDateTime startTime;
    
    @Indexed
    private LocalDateTime endTime;
    
    @Indexed
    private AuctionStatus status;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SellerInfo {
        private String userId;
        private String username;
        private Double rating;
    }
    
    public enum AuctionStatus {
        DRAFT,
        ACTIVE,
        CLOSING,
        CLOSED,
        CANCELLED
    }
}
