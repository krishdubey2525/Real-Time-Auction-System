package com.auction.auction_system.scheduler;

import com.auction.auction_system.service.AuctionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AuctionScheduler {

    private final AuctionService auctionService;

    public AuctionScheduler(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    // Check auction status every second.
    @Scheduled(fixedRate = 1000)
    public void updateAuctionStatuses() {

        auctionService.updateAuctionStatuses();
    }
}