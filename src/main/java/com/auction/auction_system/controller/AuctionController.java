package com.auction.auction_system.controller;

import com.auction.auction_system.dto.AuctionResponse;
import com.auction.auction_system.dto.AuctionWinnerResponse;
import com.auction.auction_system.dto.CreateAuctionRequest;
import com.auction.auction_system.dto.UpdateAuctionRequest;
import com.auction.auction_system.entity.AuctionStatus;
import com.auction.auction_system.service.AuctionService;

import org.springframework.web.bind.annotation.PathVariable;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auctions")
public class AuctionController {

    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @PostMapping
    public ResponseEntity<AuctionResponse> createAuction(
            @Valid @RequestBody CreateAuctionRequest request,
            Authentication authentication) {

        AuctionResponse response =
                auctionService.createAuction(request, authentication);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @GetMapping
    public ResponseEntity<List<AuctionResponse>> getAllAuctions() {

        List<AuctionResponse> auctions = auctionService.getAllAuctions();

        return ResponseEntity.ok(auctions);
    }
    @GetMapping("/{auctionId}")
    public ResponseEntity<AuctionResponse> getAuctionById(
            @PathVariable Long auctionId) {

        AuctionResponse response =
                auctionService.getAuctionById(auctionId);

        return ResponseEntity.ok(response);
    }
    @PutMapping("/{auctionId}")
    public ResponseEntity<AuctionResponse> updateAuction(
            @PathVariable Long auctionId,
            @Valid @RequestBody UpdateAuctionRequest request,
            Authentication authentication) {

        AuctionResponse response =
                auctionService.updateAuction(auctionId, request, authentication);

        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/{auctionId}")
    public ResponseEntity<String> deleteAuction(
            @PathVariable Long auctionId,
            Authentication authentication) {

        auctionService.deleteAuction(auctionId, authentication);

        return ResponseEntity.ok("Auction deleted successfully");
    }
    @GetMapping("/search")
    public ResponseEntity<List<AuctionResponse>> searchAuctions(
            @RequestParam String title) {

        List<AuctionResponse> auctions =
                auctionService.searchAuctions(title);

        return ResponseEntity.ok(auctions);
    }
    @GetMapping("/status/{status}")
    public ResponseEntity<List<AuctionResponse>> getAuctionsByStatus(
            @PathVariable AuctionStatus status) {

        List<AuctionResponse> auctions =
                auctionService.getAuctionsByStatus(status);

        return ResponseEntity.ok(auctions);
    }
    @PostMapping("/{auctionId}/declare-winner")
    public ResponseEntity<AuctionWinnerResponse> declareWinner(
            @PathVariable Long auctionId,
            Authentication authentication) {

        AuctionWinnerResponse response =
                auctionService.declareWinner(auctionId, authentication);

        return ResponseEntity.ok(response);
    }
    @PostMapping("/{auctionId}/end")
    public ResponseEntity<AuctionWinnerResponse> endAuction(
            @PathVariable Long auctionId,
            Authentication authentication) {

        AuctionWinnerResponse response =
                auctionService.endAuction(auctionId, authentication);

        return ResponseEntity.ok(response);
    }
}