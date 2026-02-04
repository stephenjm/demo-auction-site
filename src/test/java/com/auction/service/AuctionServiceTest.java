package com.auction.service;

import com.auction.model.dto.CreateAuctionRequest;
import com.auction.model.entity.Auction;
import com.auction.model.entity.UserProfile;
import com.auction.repository.mongodb.AuctionRepository;
import com.auction.repository.mongodb.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuctionServiceTest {
    
    @Mock
    private AuctionRepository auctionRepository;
    
    @Mock
    private UserProfileRepository userProfileRepository;
    
    @InjectMocks
    private AuctionService auctionService;
    
    private UserProfile testUser;
    private Auction testAuction;
    private CreateAuctionRequest createRequest;
    
    @BeforeEach
    void setUp() {
        testUser = UserProfile.builder()
                .id("user123")
                .username("testuser")
                .email("test@example.com")
                .rating(4.5)
                .roles(Set.of("USER"))
                .build();
        
        testAuction = Auction.builder()
                .id("auction123")
                .title("Test Auction")
                .description("Test Description")
                .category("Electronics")
                .startPrice(BigDecimal.valueOf(100))
                .currentBid(BigDecimal.valueOf(100))
                .bidCount(0)
                .seller(Auction.SellerInfo.builder()
                        .userId("user123")
                        .username("testuser")
                        .rating(4.5)
                        .build())
                .status(Auction.AuctionStatus.ACTIVE)
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusDays(1))
                .build();
        
        createRequest = CreateAuctionRequest.builder()
                .title("Test Auction")
                .description("Test Description")
                .category("Electronics")
                .startPrice(BigDecimal.valueOf(100))
                .startTime(LocalDateTime.now().plusHours(1))
                .endTime(LocalDateTime.now().plusDays(1))
                .build();
    }
    
    @Test
    void testCreateAuction_Success() {
        // Arrange
        when(userProfileRepository.findByUsername(anyString())).thenReturn(Optional.of(testUser));
        when(auctionRepository.save(any(Auction.class))).thenReturn(testAuction);
        
        // Act
        Auction result = auctionService.createAuction(createRequest, "testuser");
        
        // Assert
        assertNotNull(result);
        assertEquals("Test Auction", result.getTitle());
        assertEquals("user123", result.getSeller().getUserId());
        assertEquals(Auction.AuctionStatus.ACTIVE, result.getStatus());
        
        verify(auctionRepository).save(any(Auction.class));
    }
    
    @Test
    void testGetAuction_Success() {
        // Arrange
        when(auctionRepository.findById(anyString())).thenReturn(Optional.of(testAuction));
        
        // Act
        Auction result = auctionService.getAuction("auction123");
        
        // Assert
        assertNotNull(result);
        assertEquals("auction123", result.getId());
        assertEquals("Test Auction", result.getTitle());
    }
    
    @Test
    void testGetAuction_NotFound() {
        // Arrange
        when(auctionRepository.findById(anyString())).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(com.auction.exception.AuctionNotFoundException.class, () -> {
            auctionService.getAuction("nonexistent");
        });
    }
    
    @Test
    void testListAuctions() {
        // Arrange
        Page<Auction> auctionPage = new PageImpl<>(List.of(testAuction));
        when(auctionRepository.findByStatus(any(), any(Pageable.class))).thenReturn(auctionPage);
        
        // Act
        Page<Auction> result = auctionService.listAuctions(PageRequest.of(0, 20));
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Test Auction", result.getContent().get(0).getTitle());
    }
    
    @Test
    void testUpdateAuctionBid() {
        // Arrange
        when(auctionRepository.findById(anyString())).thenReturn(Optional.of(testAuction));
        when(auctionRepository.save(any(Auction.class))).thenReturn(testAuction);
        
        // Act
        auctionService.updateAuctionBid("auction123", BigDecimal.valueOf(200));
        
        // Assert
        verify(auctionRepository).save(argThat(auction -> 
            auction.getCurrentBid().equals(BigDecimal.valueOf(200)) &&
            auction.getBidCount() == 1
        ));
    }
    
    @Test
    void testCloseAuction() {
        // Arrange
        when(auctionRepository.findById(anyString())).thenReturn(Optional.of(testAuction));
        when(auctionRepository.save(any(Auction.class))).thenReturn(testAuction);
        
        // Act
        auctionService.closeAuction("auction123", "winner123");
        
        // Assert
        verify(auctionRepository).save(argThat(auction ->
            auction.getStatus() == Auction.AuctionStatus.CLOSED &&
            auction.getWinner().equals("winner123") &&
            auction.getCurrentOwner().equals("winner123")
        ));
    }
}
