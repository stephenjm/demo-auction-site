package com.auction.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Slf4j
@Controller
@RequiredArgsConstructor
public class BidWebSocketHandler {
    
    @MessageMapping("/auction/{auctionId}/subscribe")
    @SendTo("/topic/auction/{auctionId}")
    public String subscribeToAuction(@DestinationVariable String auctionId) {
        log.info("Client subscribed to auction: {}", auctionId);
        return "Subscribed to auction: " + auctionId;
    }
}
