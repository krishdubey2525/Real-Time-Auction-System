package com.auction.auction_system.dto;

import java.math.BigDecimal;

public record AuctionWinnerResponse(
        Long auctionId,
        String auctionTitle,
        String status,
        Long winnerId,
        String winnerName,
        BigDecimal winningBid
) {
}