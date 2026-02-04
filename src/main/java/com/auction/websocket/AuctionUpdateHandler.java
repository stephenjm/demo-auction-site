package com.auction.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Slf4j
@Controller
@RequiredArgsConstructor
public class AuctionUpdateHandler {
    
    @MessageMapping("/auction/updates")
    @SendTo("/topic/auction/updates")
    public String handleAuctionUpdate(String message) {
        log.info("Received auction update: {}", message);
        return message;
    }
}
