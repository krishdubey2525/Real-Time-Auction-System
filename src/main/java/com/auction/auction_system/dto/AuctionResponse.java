package com.auction.auction_system.dto;

import com.auction.auction_system.entity.AuctionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AuctionResponse(

        Long id,
        String title,
        String description,
        BigDecimal startingPrice,
        BigDecimal currentPrice,
        LocalDateTime startTime,
        LocalDateTime endTime,
        AuctionStatus status,
        Long sellerId,
        String sellerName,
        Long winnerId,
        String winnerName,
        LocalDateTime createdAt

) {}