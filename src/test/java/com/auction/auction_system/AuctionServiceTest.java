package com.auction.auction_system;
import com.auction.auction_system.dto.AuctionResponse;
import com.auction.auction_system.dto.AuctionWinnerResponse;
import com.auction.auction_system.dto.CreateAuctionRequest;
import com.auction.auction_system.entity.Auction;
import com.auction.auction_system.entity.AuctionStatus;
import com.auction.auction_system.entity.Bid;
import com.auction.auction_system.entity.Role;
import com.auction.auction_system.entity.User;
import com.auction.auction_system.repository.AuctionRepository;
import com.auction.auction_system.repository.BidRepository;
import com.auction.auction_system.repository.UserRepository;

import com.auction.auction_system.service.AuctionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuctionServiceTest {

    @Mock
    private AuctionRepository auctionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BidRepository bidRepository;

    @Mock
    private Authentication authentication;

    @Mock
    private User seller;

    @InjectMocks
    private AuctionService auctionService;

    private LocalDateTime now;

    @BeforeEach
    void setUp() {

        now = LocalDateTime.now();

        when(authentication.getName())
                .thenReturn("seller@gmail.com");

        when(seller.getId()).thenReturn(1L);
        when(seller.getName()).thenReturn("Seller");
        when(seller.getEmail()).thenReturn("seller@gmail.com");
        when(seller.getRole()).thenReturn(Role.SELLER);

        when(userRepository.findByEmail("seller@gmail.com"))
                .thenReturn(Optional.of(seller));
    }

    // 1. Successful auction creation

    @Test
    void shouldCreateAuctionSuccessfully() {

        CreateAuctionRequest request = new CreateAuctionRequest(
                "Dell Laptop",
                "Gaming laptop with 16GB RAM",
                new BigDecimal("40000"),
                now.plusHours(1),
                now.plusHours(3)
        );

        when(auctionRepository.save(any(Auction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AuctionResponse response =
                auctionService.createAuction(request, authentication);

        assertNotNull(response);
        assertEquals("Dell Laptop", response.title());
        assertEquals(AuctionStatus.UPCOMING, response.status());
        assertEquals(new BigDecimal("40000"), response.startingPrice());
        assertEquals(1L, response.sellerId());

        verify(auctionRepository, times(1))
                .save(any(Auction.class));
    }

    // 2. Invalid auction time

    @Test
    void shouldRejectAuctionWhenEndTimeIsBeforeStartTime() {

        CreateAuctionRequest request = new CreateAuctionRequest(
                "Dell Laptop",
                "Gaming laptop",
                new BigDecimal("40000"),
                now.plusHours(3),
                now.plusHours(1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> auctionService.createAuction(request, authentication)
        );

        verify(auctionRepository, never())
                .save(any(Auction.class));
    }

    // 3. Get auction successfully

    @Test
    void shouldGetAuctionByIdSuccessfully() {

        Auction auction = createAuction(AuctionStatus.ACTIVE);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        AuctionResponse response =
                auctionService.getAuctionById(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Dell Laptop", response.title());
        assertEquals(AuctionStatus.ACTIVE, response.status());
    }

    // 4. Auction not found

    @Test
    void shouldThrowExceptionWhenAuctionDoesNotExist() {

        when(auctionRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> auctionService.getAuctionById(99L)
        );
    }

    // 5. Successful auction cancellation

    @Test
    void shouldCancelUpcomingAuctionSuccessfully() {

        Auction auction = createAuction(AuctionStatus.UPCOMING);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        auctionService.cancelAuction(1L, authentication);

        assertEquals(AuctionStatus.CANCELLED, auction.getStatus());

        verify(auctionRepository).save(auction);
    }

    // 6. Another seller cannot cancel the auction

    @Test
    void shouldPreventAnotherSellerFromCancellingAuction() {

        Auction auction = createAuction(AuctionStatus.UPCOMING);

        when(authentication.getName())
                .thenReturn("another@gmail.com");

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertThrows(
                ResponseStatusException.class,
                () -> auctionService.cancelAuction(1L, authentication)
        );

        assertEquals(AuctionStatus.UPCOMING, auction.getStatus());

        verify(auctionRepository, never()).save(any(Auction.class));
    }

    // 7. Successful early auction ending

    @Test
    void shouldEndAuctionAndDeclareLatestBidderAsWinner() {

        Auction auction = createAuction(AuctionStatus.ACTIVE);

        User bidder = mock(User.class);

        when(bidder.getId()).thenReturn(2L);
        when(bidder.getName()).thenReturn("Rahul");

        Bid latestBid = mock(Bid.class);

        when(latestBid.getBidder()).thenReturn(bidder);
        when(latestBid.getAmount()).thenReturn(new BigDecimal("50000"));

        when(auctionRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(auction));

        when(bidRepository.findTopByAuctionOrderByBidTimeDesc(auction))
                .thenReturn(Optional.of(latestBid));

        AuctionWinnerResponse response =
                auctionService.endAuction(1L, authentication);

        assertNotNull(response);
        assertEquals(AuctionStatus.ENDED, auction.getStatus());
        assertEquals(bidder, auction.getWinner());

        verify(auctionRepository).save(auction);
    }

    // 8. Upcoming auction becomes active automatically

    @Test
    void shouldActivateAuctionWhenStartTimeIsReached() {

        Auction auction = Auction.builder()
                .id(1L)
                .title("Dell Laptop")
                .description("Gaming laptop")
                .startingPrice(new BigDecimal("40000"))
                .currentPrice(new BigDecimal("40000"))
                .startTime(now.minusMinutes(1))
                .endTime(now.plusHours(1))
                .status(AuctionStatus.UPCOMING)
                .seller(seller)
                .build();

        when(auctionRepository.findAll())
                .thenReturn(List.of(auction));

        when(auctionRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(auction));

        auctionService.updateAuctionStatuses();

        assertEquals(AuctionStatus.ACTIVE, auction.getStatus());
    }

    // 9. Auction ends after 30 seconds without another bid

    @Test
    void shouldEndAuctionAfterInactivityTimeout() {

        Auction auction = Auction.builder()
                .id(1L)
                .title("Dell Laptop")
                .description("Gaming laptop")
                .startingPrice(new BigDecimal("40000"))
                .currentPrice(new BigDecimal("50000"))
                .startTime(now.minusMinutes(2))
                .endTime(now.plusMinutes(5))
                .lastBidTime(now.minusSeconds(31))
                .status(AuctionStatus.ACTIVE)
                .seller(seller)
                .build();

        User bidder = mock(User.class);

        Bid latestBid = mock(Bid.class);

        when(latestBid.getBidder()).thenReturn(bidder);

        when(auctionRepository.findAll())
                .thenReturn(List.of(auction));

        when(auctionRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(auction));

        when(bidRepository.findTopByAuctionOrderByBidTimeDesc(auction))
                .thenReturn(Optional.of(latestBid));

        auctionService.updateAuctionStatuses();

        assertEquals(AuctionStatus.ENDED, auction.getStatus());
        assertEquals(bidder, auction.getWinner());
    }

    // Helper method

    private Auction createAuction(AuctionStatus status) {

        return Auction.builder()
                .id(1L)
                .title("Dell Laptop")
                .description("Gaming laptop with 16GB RAM")
                .startingPrice(new BigDecimal("40000"))
                .currentPrice(new BigDecimal("40000"))
                .startTime(now.minusHours(1))
                .endTime(now.plusHours(2))
                .status(status)
                .seller(seller)
                .build();
    }
}
