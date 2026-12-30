package com.auction.auction_system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BidResponse(

        Long bidId,

        BigDecimal amount,

        LocalDateTime bidTime,

        Long auctionId,

        String auctionTitle,

        Long bidderId,

        String bidderName

) {}