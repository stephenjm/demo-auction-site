package com.auction.service;

import com.auction.model.dto.BidResponse;
import com.auction.model.dto.PlaceBidRequest;
import com.auction.model.entity.Auction;
import com.auction.model.entity.UserProfile;
import com.auction.repository.mongodb.UserProfileRepository;
import com.auction.repository.postgres.AuditRepository;
import com.auction.repository.postgres.TransactionRepository;
import com.auction.repository.redis.BidQueueRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BidServiceTest {
    
    @Mock
    private AuctionService auctionService;
    
    @Mock
    private BidQueueRepository bidQueueRepository;
    
    @Mock
    private TransactionRepository transactionRepository;
    
    @Mock
    private AuditRepository auditRepository;
    
    @Mock
    private RedisTemplate<String, Object> redisTemplate;
    
    @Mock
    private RealtimeService realtimeService;
    
    @Mock
    private ObjectMapper objectMapper;
    
    @InjectMocks
    private BidService bidService;
    
    private Auction testAuction;
    private PlaceBidRequest bidRequest;
    
    @BeforeEach
    void setUp() {
        testAuction = Auction.builder()
                .id("auction123")
                .title("Test Auction")
                .currentBid(BigDecimal.valueOf(100))
                .startPrice(BigDecimal.valueOf(50))
                .bidCount(5)
                .seller(Auction.SellerInfo.builder()
                        .userId("seller123")
                        .username("seller")
                        .build())
                .status(Auction.AuctionStatus.ACTIVE)
                .endTime(LocalDateTime.now().plusHours(1))
                .build();
        
        bidRequest = PlaceBidRequest.builder()
                .auctionId("auction123")
                .amount(BigDecimal.valueOf(150))
                .build();
    }
    
    @Test
    void testPlaceBid_Success() throws Exception {
        // Arrange
        when(auctionService.getAuction(anyString())).thenReturn(testAuction);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        when(redisTemplate.execute(
                any(DefaultRedisScript.class),
                anyList(),
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                anyString()
        )).thenReturn(1L); // Bid accepted
        
        // Act
        BidResponse response = bidService.placeBid(bidRequest, "testuser", "user123");
        
        // Assert
        assertNotNull(response);
        assertTrue(response.getAccepted());
        assertEquals("Bid placed successfully", response.getMessage());
        assertEquals(bidRequest.getAmount(), response.getAmount());
        
        verify(auctionService).updateAuctionBid(eq("auction123"), eq(BigDecimal.valueOf(150)));
        verify(transactionRepository).save(any());
        verify(auditRepository).save(any());
        verify(realtimeService).broadcastBidUpdate(any());
    }
    
    @Test
    void testPlaceBid_Rejected() throws Exception {
        // Arrange
        when(auctionService.getAuction(anyString())).thenReturn(testAuction);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        when(redisTemplate.execute(
                any(DefaultRedisScript.class),
                anyList(),
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                anyString()
        )).thenReturn(0L); // Bid rejected
        
        // Act
        BidResponse response = bidService.placeBid(bidRequest, "testuser", "user123");
        
        // Assert
        assertNotNull(response);
        assertFalse(response.getAccepted());
        assertEquals("Bid rejected", response.getMessage());
        
        verify(auctionService, never()).updateAuctionBid(any(), any());
        verify(transactionRepository, never()).save(any());
    }
    
    @Test
    void testPlaceBid_AuctionNotActive() {
        // Arrange
        testAuction.setStatus(Auction.AuctionStatus.CLOSED);
        when(auctionService.getAuction(anyString())).thenReturn(testAuction);
        
        // Act & Assert
        assertThrows(com.auction.exception.InvalidBidException.class, () -> {
            bidService.placeBid(bidRequest, "testuser", "user123");
        });
    }
    
    @Test
    void testPlaceBid_SellerCannotBid() {
        // Arrange
        when(auctionService.getAuction(anyString())).thenReturn(testAuction);
        
        // Act & Assert
        assertThrows(com.auction.exception.InvalidBidException.class, () -> {
            bidService.placeBid(bidRequest, "seller", "seller123");
        });
    }
}
