package com.auction.repository.mongodb;

import com.auction.model.entity.Auction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuctionRepository extends MongoRepository<Auction, String> {
    
    Page<Auction> findByStatus(Auction.AuctionStatus status, Pageable pageable);
    
    Page<Auction> findByCategory(String category, Pageable pageable);
    
    Page<Auction> findBySellerUserId(String userId, Pageable pageable);
    
    @Query("{ 'status': ?0, 'endTime': { $gt: ?1 } }")
    List<Auction> findActiveAuctionsEndingBefore(Auction.AuctionStatus status, LocalDateTime time);
    
    @Query("{ 'title': { $regex: ?0, $options: 'i' } }")
    Page<Auction> searchByTitle(String keyword, Pageable pageable);
}
