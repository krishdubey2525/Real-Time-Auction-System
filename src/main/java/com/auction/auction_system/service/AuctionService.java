package com.auction.auction_system.service;

import com.auction.auction_system.dto.AuctionResponse;
import com.auction.auction_system.dto.AuctionWinnerResponse;
import com.auction.auction_system.dto.CreateAuctionRequest;
import com.auction.auction_system.dto.UpdateAuctionRequest;
import com.auction.auction_system.entity.Auction;
import com.auction.auction_system.entity.AuctionStatus;
import com.auction.auction_system.entity.Bid;
import com.auction.auction_system.entity.Role;
import com.auction.auction_system.entity.User;
import com.auction.auction_system.repository.AuctionRepository;
import com.auction.auction_system.repository.BidRepository;
import com.auction.auction_system.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuctionService {

    private static final int COUNTDOWN_SECONDS = 30;

    private final AuctionRepository auctionRepository;
    private final UserRepository userRepository;
    private final BidRepository bidRepository;

    public AuctionService(
            AuctionRepository auctionRepository,
            UserRepository userRepository,
            BidRepository bidRepository) {

        this.auctionRepository = auctionRepository;
        this.userRepository = userRepository;
        this.bidRepository = bidRepository;
    }

    @Transactional
    @PreAuthorize("hasRole('SELLER')")
    public AuctionResponse createAuction(
            CreateAuctionRequest request,
            Authentication authentication) {

        User seller = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Seller not found"));

        if (seller.getRole() != Role.SELLER) {
            throw new RuntimeException("Only sellers can create auctions");
        }

        if (!request.endTime().isAfter(request.startTime())) {
            throw new IllegalArgumentException(
                    "End time must be after start time");
        }

        LocalDateTime now = LocalDateTime.now();

        AuctionStatus status;

        if (!now.isBefore(request.endTime())) {
            status = AuctionStatus.ENDED;
        } else if (!now.isBefore(request.startTime())) {
            status = AuctionStatus.ACTIVE;
        } else {
            status = AuctionStatus.UPCOMING;
        }

        Auction auction = Auction.builder()
                .title(request.title().trim())
                .description(request.description().trim())
                .startingPrice(request.startingPrice())
                .currentPrice(request.startingPrice())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .status(status)
                .seller(seller)
                .build();

        Auction savedAuction = auctionRepository.save(auction);

        return mapToResponse(savedAuction);
    }

    private AuctionResponse mapToResponse(Auction auction) {

        return new AuctionResponse(
                auction.getId(),
                auction.getTitle(),
                auction.getDescription(),
                auction.getStartingPrice(),
                auction.getCurrentPrice(),
                auction.getStartTime(),
                auction.getEndTime(),
                auction.getStatus(),
                auction.getSeller().getId(),
                auction.getSeller().getName(),

                auction.getWinner() != null
                        ? auction.getWinner().getId() : null,

                auction.getWinner() != null
                        ? auction.getWinner().getName() : null,

                auction.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<AuctionResponse> getAllAuctions() {

        return auctionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AuctionResponse getAuctionById(Long auctionId) {

        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Auction not found with ID: " + auctionId
                        ));

        return mapToResponse(auction);
    }

    @Transactional
    @PreAuthorize("hasRole('SELLER')")
    public AuctionResponse updateAuction(
            Long auctionId,
            UpdateAuctionRequest request,
            Authentication authentication) {

        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Auction not found"
                        ));

        if (!auction.getSeller().getEmail()
                .equals(authentication.getName())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update another seller's auction"
            );
        }

        if (auction.getStatus() != AuctionStatus.UPCOMING) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only upcoming auctions can be updated"
            );
        }

        if (!request.endTime().isAfter(request.startTime())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be after start time"
            );
        }

        auction.setTitle(request.title().trim());
        auction.setDescription(request.description().trim());
        auction.setStartingPrice(request.startingPrice());
        auction.setCurrentPrice(request.startingPrice());
        auction.setStartTime(request.startTime());
        auction.setEndTime(request.endTime());

        Auction updatedAuction = auctionRepository.save(auction);

        return mapToResponse(updatedAuction);
    }

    @Transactional
    @PreAuthorize("hasRole('SELLER')")
    public void cancelAuction(
            Long auctionId,
            Authentication authentication) {

        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Auction not found"
                        ));

        if (!auction.getSeller().getEmail()
                .equals(authentication.getName())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot cancel another seller's auction"
            );
        }

        if (auction.getStatus() != AuctionStatus.UPCOMING) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only upcoming auctions can be cancelled"
            );
        }

        auction.setStatus(AuctionStatus.CANCELLED);

        auctionRepository.save(auction);
    }

    @Transactional
    @PreAuthorize("hasRole('SELLER')")
    public void deleteAuction(
            Long auctionId,
            Authentication authentication) {

        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Auction not found"
                        ));

        if (!auction.getSeller().getEmail()
                .equals(authentication.getName())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot delete another seller's auction"
            );
        }

        bidRepository.deleteByAuction(auction);

        auctionRepository.delete(auction);
    }

    @Transactional
    @PreAuthorize("hasRole('SELLER')")
    public AuctionWinnerResponse endAuction(
            Long auctionId,
            Authentication authentication) {

        Auction auction = auctionRepository.findByIdForUpdate(auctionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Auction not found"
                        ));

        if (!auction.getSeller().getEmail()
                .equals(authentication.getName())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot end another seller's auction"
            );
        }

        if (auction.getStatus() != AuctionStatus.ACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only active auctions can be ended early"
            );
        }

        Bid latestBid = bidRepository
                .findTopByAuctionOrderByBidTimeDesc(auction)
                .orElse(null);

        auction.setWinner(
                latestBid != null ? latestBid.getBidder() : null
        );

        auction.setStatus(AuctionStatus.ENDED);

        // Keep the original scheduled endTime unchanged.
        auctionRepository.save(auction);

        return new AuctionWinnerResponse(
                auction.getId(),
                auction.getTitle(),
                auction.getStatus().name(),
                latestBid != null
                        ? latestBid.getBidder().getId() : null,
                latestBid != null
                        ? latestBid.getBidder().getName() : null,
                latestBid != null
                        ? latestBid.getAmount() : null
        );
    }

    @Transactional(readOnly = true)
    public List<AuctionResponse> searchAuctions(String title) {

        if (title == null || title.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search title cannot be empty"
            );
        }

        return auctionRepository
                .findByTitleContainingIgnoreCaseAndStatusNot(
                        title.trim(),
                        AuctionStatus.CANCELLED
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuctionResponse> getAuctionsByStatus(AuctionStatus status) {

        return auctionRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    @PreAuthorize("hasRole('SELLER')")
    public AuctionWinnerResponse declareWinner(
            Long auctionId,
            Authentication authentication) {

        Auction auction = auctionRepository.findByIdForUpdate(auctionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Auction not found"
                        ));

        if (!auction.getSeller().getEmail()
                .equals(authentication.getName())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to declare the winner"
            );
        }

        if (auction.getStatus() == AuctionStatus.CANCELLED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cancelled auctions cannot have a winner"
            );
        }

        if (auction.getStatus() != AuctionStatus.ENDED
                && LocalDateTime.now().isBefore(auction.getEndTime())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Auction has not ended yet"
            );
        }

        Bid latestBid = bidRepository
                .findTopByAuctionOrderByBidTimeDesc(auction)
                .orElse(null);

        auction.setWinner(
                latestBid != null ? latestBid.getBidder() : null
        );

        auction.setStatus(AuctionStatus.ENDED);

        auctionRepository.save(auction);

        return new AuctionWinnerResponse(
                auction.getId(),
                auction.getTitle(),
                auction.getStatus().name(),
                latestBid != null
                        ? latestBid.getBidder().getId() : null,
                latestBid != null
                        ? latestBid.getBidder().getName() : null,
                latestBid != null
                        ? latestBid.getAmount() : null
        );
    }

    // Automatically update auction statuses.
    @Transactional
    public void updateAuctionStatuses() {

        LocalDateTime now = LocalDateTime.now();

        // Get auction IDs, then lock each auction before updating it.
        List<Long> auctionIds = auctionRepository.findAll()
                .stream()
                .map(Auction::getId)
                .toList();

        for (Long auctionId : auctionIds) {

            Auction auction = auctionRepository
                    .findByIdForUpdate(auctionId)
                    .orElse(null);

            if (auction == null) {
                continue;
            }

            if (auction.getStatus() == AuctionStatus.CANCELLED
                    || auction.getStatus() == AuctionStatus.ENDED) {
                continue;
            }

            // Condition 1: Original scheduled end time reached.
            boolean scheduledEndReached =
                    !now.isBefore(auction.getEndTime());

            // Condition 2: 30 seconds passed without another bid.
            boolean inactivityTimeoutReached =
                    auction.getLastBidTime() != null
                            && !now.isBefore(
                            auction.getLastBidTime()
                                    .plusSeconds(COUNTDOWN_SECONDS)
                    );

            if (scheduledEndReached || inactivityTimeoutReached) {

                Bid latestBid = bidRepository
                        .findTopByAuctionOrderByBidTimeDesc(auction)
                        .orElse(null);

                auction.setWinner(
                        latestBid != null
                                ? latestBid.getBidder()
                                : null
                );

                auction.setStatus(AuctionStatus.ENDED);

            } else if (!now.isBefore(auction.getStartTime())) {

                auction.setStatus(AuctionStatus.ACTIVE);

            } else {

                auction.setStatus(AuctionStatus.UPCOMING);
            }
        }
    }
}