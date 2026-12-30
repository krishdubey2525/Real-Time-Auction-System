package com.auction.auction_system;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import com.auction.auction_system.dto.BidResponse;
import com.auction.auction_system.dto.PlaceBidRequest;
import com.auction.auction_system.entity.*;
import com.auction.auction_system.repository.AuctionRepository;
import com.auction.auction_system.repository.BidRepository;
import com.auction.auction_system.repository.UserRepository;
import com.auction.auction_system.service.BidService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BidServiceTest {

    @Mock
    private BidRepository bidRepository;

    @Mock
    private AuctionRepository auctionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private Authentication authentication;

    @Mock
    private User bidder;

    @Mock
    private User seller;

    @Mock
    private Auction auction;

    @InjectMocks
    private BidService bidService;

    private final Long auctionId = 1L;

    private PlaceBidRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new PlaceBidRequest(
                new BigDecimal("50000")
        );
    }

    private void prepareValidScenario() {

        when(authentication.getName())
                .thenReturn("buyer@gmail.com");

        when(userRepository.findByEmail("buyer@gmail.com"))
                .thenReturn(Optional.of(bidder));

        when(bidder.getId()).thenReturn(10L);

        when(bidder.getRole()).thenReturn(Role.BUYER);

        when(bidder.getName()).thenReturn("Rahul");

        when(seller.getId()).thenReturn(20L);

        when(auction.getSeller()).thenReturn(seller);

        when(auction.getStatus()).thenReturn(AuctionStatus.ACTIVE);

        when(auction.getStartTime())
                .thenReturn(LocalDateTime.now().minusMinutes(5));

        when(auction.getEndTime())
                .thenReturn(LocalDateTime.now().plusMinutes(30));

        when(auction.getCurrentPrice())
                .thenReturn(new BigDecimal("40000"));

        when(auction.getId()).thenReturn(auctionId);

        when(auction.getTitle()).thenReturn("Dell Gaming Laptop");

        when(auctionRepository.findByIdForUpdate(auctionId))
                .thenReturn(Optional.of(auction));

        when(bidRepository.findTopByAuctionOrderByBidTimeDesc(auction))
                .thenReturn(Optional.empty());
    }

    @Test
    void placeBidSuccessfully() {

        prepareValidScenario();

        Bid savedBid = mock(Bid.class);

        when(savedBid.getId()).thenReturn(101L);

        when(savedBid.getAmount())
                .thenReturn(new BigDecimal("50000"));

        when(savedBid.getBidTime())
                .thenReturn(LocalDateTime.now());

        when(bidRepository.save(any(Bid.class)))
                .thenReturn(savedBid);

        BidResponse response = bidService.placeBid(
                auctionId,
                validRequest,
                authentication
        );

        assertNotNull(response);

        verify(bidRepository).save(any(Bid.class));

        verify(auction).setCurrentPrice(
                new BigDecimal("50000")
        );

        verify(auction).setLastBidTime(any(LocalDateTime.class));

        verify(auctionRepository).save(auction);

        verify(messagingTemplate).convertAndSend(
                eq("/topic/auction/" + auctionId),
                any(BidResponse.class)
        );
    }

    @Test
    void shouldRejectBidLowerThanCurrentPrice() {

        prepareValidScenario();

        PlaceBidRequest invalidRequest =
                new PlaceBidRequest(new BigDecimal("30000"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bidService.placeBid(
                        auctionId,
                        invalidRequest,
                        authentication
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(bidRepository, never()).save(any(Bid.class));
    }

    @Test
    void shouldPreventSellerFromBiddingOnOwnAuction() {

        prepareValidScenario();

        when(seller.getId()).thenReturn(10L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bidService.placeBid(
                        auctionId,
                        validRequest,
                        authentication
                )
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );

        verify(bidRepository, never()).save(any(Bid.class));
    }

    @Test
    void shouldPreventConsecutiveBidsBySameBuyer() {

        prepareValidScenario();

        Bid previousBid = mock(Bid.class);

        User previousBidder = mock(User.class);

        when(previousBid.getBidder()).thenReturn(previousBidder);

        when(previousBidder.getId()).thenReturn(10L);

        when(bidRepository.findTopByAuctionOrderByBidTimeDesc(auction))
                .thenReturn(Optional.of(previousBid));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bidService.placeBid(
                        auctionId,
                        validRequest,
                        authentication
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(bidRepository, never()).save(any(Bid.class));
    }

    @Test
    void shouldRejectBidWhenCountdownExpires() {

        prepareValidScenario();

        when(auction.getLastBidTime())
                .thenReturn(LocalDateTime.now().minusSeconds(31));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bidService.placeBid(
                        auctionId,
                        validRequest,
                        authentication
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(bidRepository, never()).save(any(Bid.class));
    }
}
