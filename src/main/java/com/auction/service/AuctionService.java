package com.auction.service;

import com.auction.exception.AuctionNotFoundException;
import com.auction.model.dto.CreateAuctionRequest;
import com.auction.model.entity.Auction;
import com.auction.model.entity.UserProfile;
import com.auction.repository.mongodb.AuctionRepository;
import com.auction.repository.mongodb.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuctionService {
    
    private final AuctionRepository auctionRepository;
    private final UserProfileRepository userProfileRepository;
    
    public Auction createAuction(CreateAuctionRequest request, String username) {
        log.info("Creating auction: {} by user: {}", request.getTitle(), username);
        
        UserProfile seller = userProfileRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Seller not found"));
        
        Auction auction = Auction.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .images(request.getImages())
                .category(request.getCategory())
                .startPrice(request.getStartPrice())
                .currentBid(request.getStartPrice())
                .bidCount(0)
                .seller(Auction.SellerInfo.builder()
                        .userId(seller.getId())
                        .username(seller.getUsername())
                        .rating(seller.getRating())
                        .build())
                .currentOwner(seller.getId())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(Auction.AuctionStatus.ACTIVE)
                .build();
        
        auction = auctionRepository.save(auction);
        log.info("Auction created: {}", auction.getId());
        
        return auction;
    }
    
    public Auction getAuction(String id) {
        return auctionRepository.findById(id)
                .orElseThrow(() -> new AuctionNotFoundException("Auction not found: " + id));
    }
    
    public Page<Auction> listAuctions(Pageable pageable) {
        return auctionRepository.findByStatus(Auction.AuctionStatus.ACTIVE, pageable);
    }
    
    public Page<Auction> listAuctionsByCategory(String category, Pageable pageable) {
        return auctionRepository.findByCategory(category, pageable);
    }
    
    public Page<Auction> searchAuctions(String keyword, Pageable pageable) {
        return auctionRepository.searchByTitle(keyword, pageable);
    }
    
    public Page<Auction> listUserAuctions(String username, Pageable pageable) {
        UserProfile user = userProfileRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return auctionRepository.findBySellerUserId(user.getId(), pageable);
    }
    
    public void updateAuctionBid(String auctionId, BigDecimal newBid) {
        Auction auction = getAuction(auctionId);
        auction.setCurrentBid(newBid);
        auction.setBidCount(auction.getBidCount() + 1);
        auctionRepository.save(auction);
        log.info("Auction {} bid updated to: {}", auctionId, newBid);
    }
    
    public void closeAuction(String auctionId, String winnerId) {
        log.info("Closing auction: {} with winner: {}", auctionId, winnerId);
        
        Auction auction = getAuction(auctionId);
        auction.setStatus(Auction.AuctionStatus.CLOSED);
        auction.setWinner(winnerId);
        auction.setCurrentOwner(winnerId);
        auctionRepository.save(auction);
        
        log.info("Auction closed: {}", auctionId);
    }
}
