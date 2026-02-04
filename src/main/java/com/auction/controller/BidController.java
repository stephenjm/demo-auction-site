package com.auction.controller;

import com.auction.model.dto.ApiResponse;
import com.auction.model.dto.BidResponse;
import com.auction.model.dto.PlaceBidRequest;
import com.auction.model.entity.UserProfile;
import com.auction.repository.mongodb.UserProfileRepository;
import com.auction.service.BidService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/bids")
@RequiredArgsConstructor
public class BidController {
    
    private final BidService bidService;
    private final UserProfileRepository userProfileRepository;
    
    @PostMapping
    public ResponseEntity<ApiResponse<BidResponse>> placeBid(
            @Valid @RequestBody PlaceBidRequest request,
            Authentication authentication) {
        log.info("Place bid request by: {}", authentication.getName());
        
        UserProfile user = userProfileRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        BidResponse response = bidService.placeBid(request, authentication.getName(), user.getId());
        
        if (response.getAccepted()) {
            return ResponseEntity.ok(ApiResponse.success("Bid placed successfully", response));
        } else {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.<BidResponse>builder()
                            .success(false)
                            .message(response.getMessage())
                            .data(response)
                            .build());
        }
    }
}
