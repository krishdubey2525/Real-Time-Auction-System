package com.auction.auction_system.service;

import com.auction.auction_system.dto.BidResponse;
import com.auction.auction_system.dto.PlaceBidRequest;
import com.auction.auction_system.entity.Auction;
import com.auction.auction_system.entity.AuctionStatus;
import com.auction.auction_system.entity.Bid;
import com.auction.auction_system.entity.Role;
import com.auction.auction_system.entity.User;
import com.auction.auction_system.repository.AuctionRepository;
import com.auction.auction_system.repository.BidRepository;
import com.auction.auction_system.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BidService {

    private static final int COUNTDOWN_SECONDS = 30;

    private final BidRepository bidRepository;
    private final AuctionRepository auctionRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public BidService(
            BidRepository bidRepository,
            AuctionRepository auctionRepository,
            UserRepository userRepository,
            SimpMessagingTemplate messagingTemplate) {

        this.bidRepository = bidRepository;
        this.auctionRepository = auctionRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    @PreAuthorize("hasRole('BUYER')")
    public BidResponse placeBid(
            Long auctionId,
            PlaceBidRequest request,
            Authentication authentication) {

        User bidder = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Buyer not found"
                        ));

        if (bidder.getRole() != Role.BUYER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only buyers can place bids"
            );
        }

        Auction auction = auctionRepository.findByIdForUpdate(auctionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Auction not found"
                        ));

        if (auction.getSeller().getId().equals(bidder.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot bid on your own auction"
            );
        }

        if (auction.getStatus() != AuctionStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Bidding is allowed only on active auctions"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        // Check the original scheduled auction time.
        if (now.isBefore(auction.getStartTime())
                || !now.isBefore(auction.getEndTime())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Auction is not currently accepting bids"
            );
        }

        // Reject bids if the previous 30-second countdown has expired.
        LocalDateTime lastBidTime = auction.getLastBidTime();

        if (lastBidTime != null
                && !now.isBefore(
                lastBidTime.plusSeconds(COUNTDOWN_SECONDS))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Auction countdown has expired. The auction is ending."
            );
        }

        // Prevent consecutive bids by the same buyer.
        Bid latestBid = bidRepository
                .findTopByAuctionOrderByBidTimeDesc(auction)
                .orElse(null);

        if (latestBid != null
                && latestBid.getBidder().getId().equals(bidder.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot place consecutive bids. Wait for another buyer to bid first."
            );
        }

        // Validate bid amount.
        if (request.amount().compareTo(auction.getCurrentPrice()) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Bid must be greater than the current price: "
                            + auction.getCurrentPrice()
            );
        }

        // Save the new bid.
        Bid bid = Bid.builder()
                .amount(request.amount())
                .auction(auction)
                .bidder(bidder)
                .build();

        Bid savedBid = bidRepository.save(bid);

        // Update auction price.
        auction.setCurrentPrice(request.amount());

        // Reset the inactivity countdown.
        auction.setLastBidTime(now);

        auctionRepository.save(auction);

        BidResponse response = new BidResponse(
                savedBid.getId(),
                savedBid.getAmount(),
                savedBid.getBidTime(),
                auction.getId(),
                auction.getTitle(),
                bidder.getId(),
                bidder.getName()
        );

        // Notify all connected buyers about the new bid.
        messagingTemplate.convertAndSend(
                "/topic/auction/" + auctionId,
                response
        );

        return response;
    }

    @Transactional(readOnly = true)
    public List<BidResponse> getBidsForAuction(Long auctionId) {

        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Auction not found"
                        ));

        return bidRepository
                .findByAuctionOrderByBidTimeDesc(auction)
                .stream()
                .map(bid -> new BidResponse(
                        bid.getId(),
                        bid.getAmount(),
                        bid.getBidTime(),
                        auction.getId(),
                        auction.getTitle(),
                        bid.getBidder().getId(),
                        bid.getBidder().getName()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public BidResponse getHighestBid(Long auctionId) {

        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Auction not found"
                        ));

        Bid highestBid = bidRepository
                .findTopByAuctionOrderByAmountDesc(auction)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No bids found for this auction"
                        ));

        return new BidResponse(
                highestBid.getId(),
                highestBid.getAmount(),
                highestBid.getBidTime(),
                auction.getId(),
                auction.getTitle(),
                highestBid.getBidder().getId(),
                highestBid.getBidder().getName()
        );
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('BUYER')")
    public List<BidResponse> getMyBids(Authentication authentication) {

        User bidder = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Buyer not found"
                        ));

        List<Bid> bids =
                bidRepository.findByBidderOrderByBidTimeDesc(bidder);

        return bids.stream()
                .map(bid -> new BidResponse(
                        bid.getId(),
                        bid.getAmount(),
                        bid.getBidTime(),
                        bid.getAuction().getId(),
                        bid.getAuction().getTitle(),
                        bidder.getId(),
                        bidder.getName()
                ))
                .toList();
    }
}