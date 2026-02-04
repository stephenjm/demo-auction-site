package com.auction.controller;

import com.auction.model.dto.ApiResponse;
import com.auction.model.dto.CreateAuctionRequest;
import com.auction.model.entity.Auction;
import com.auction.service.AuctionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auctions")
@RequiredArgsConstructor
public class AuctionController {
    
    private final AuctionService auctionService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<Auction>> createAuction(
            @Valid @RequestBody CreateAuctionRequest request,
            Authentication authentication) {
        log.info("Create auction request by: {}", authentication.getName());
        Auction auction = auctionService.createAuction(request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Auction created successfully", auction));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Auction>> getAuction(@PathVariable String id) {
        log.info("Get auction request: {}", id);
        Auction auction = auctionService.getAuction(id);
        return ResponseEntity.ok(ApiResponse.success(auction));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<Page<Auction>>> listAuctions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("List auctions request - page: {}, size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<Auction> auctions = auctionService.listAuctions(pageable);
        return ResponseEntity.ok(ApiResponse.success(auctions));
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<Page<Auction>>> listAuctionsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("List auctions by category: {}", category);
        Pageable pageable = PageRequest.of(page, size);
        Page<Auction> auctions = auctionService.listAuctionsByCategory(category, pageable);
        return ResponseEntity.ok(ApiResponse.success(auctions));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<Auction>>> searchAuctions(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Search auctions with keyword: {}", keyword);
        Pageable pageable = PageRequest.of(page, size);
        Page<Auction> auctions = auctionService.searchAuctions(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(auctions));
    }
    
    @GetMapping("/my-auctions")
    public ResponseEntity<ApiResponse<Page<Auction>>> listUserAuctions(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("List auctions for user: {}", authentication.getName());
        Pageable pageable = PageRequest.of(page, size);
        Page<Auction> auctions = auctionService.listUserAuctions(authentication.getName(), pageable);
        return ResponseEntity.ok(ApiResponse.success(auctions));
    }
}
