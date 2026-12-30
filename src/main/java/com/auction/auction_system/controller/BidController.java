package com.auction.auction_system.controller;

import com.auction.auction_system.dto.BidResponse;
import com.auction.auction_system.dto.PlaceBidRequest;
import com.auction.auction_system.service.BidService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/bids")
public class BidController {

    private final BidService bidService;

    public BidController(BidService bidService) {
        this.bidService = bidService;
    }

    @GetMapping("/auction/{auctionId}")
    public ResponseEntity<List<BidResponse>> getBidsForAuction(
            @PathVariable Long auctionId) {

        List<BidResponse> bids =
                bidService.getBidsForAuction(auctionId);

        return ResponseEntity.ok(bids);
    }

    @PostMapping("/auction/{auctionId}")
    public ResponseEntity<BidResponse> placeBid(
            @PathVariable Long auctionId,
            @Valid @RequestBody PlaceBidRequest request,
            Authentication authentication) {

        BidResponse response =
                bidService.placeBid(auctionId, request, authentication);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/auction/{auctionId}/highest")
    public ResponseEntity<BidResponse> getHighestBid(
            @PathVariable Long auctionId) {

        BidResponse response =
                bidService.getHighestBid(auctionId);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/my-bids")
    public ResponseEntity<List<BidResponse>> getMyBids(
            Authentication authentication) {

        List<BidResponse> bids =
                bidService.getMyBids(authentication);

        return ResponseEntity.ok(bids);
    }
}