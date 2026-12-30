package com.auction.auction_system.repository;

import com.auction.auction_system.entity.Auction;
import com.auction.auction_system.entity.AuctionStatus;
import com.auction.auction_system.entity.Role;
import com.auction.auction_system.entity.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AuctionRepositoryTest {

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private UserRepository userRepository;

    private User createSeller() {

        User seller = User.builder()
                .name("Test Seller")
                .email("seller@test.com")
                .password("password123")
                .role(Role.SELLER)
                .build();

        return userRepository.save(seller);
    }

    private Auction createAuction(User seller, String title,
                                  AuctionStatus status) {

        return Auction.builder()
                .title(title)
                .description("Test auction description")
                .startingPrice(new BigDecimal("10000"))
                .currentPrice(new BigDecimal("10000"))
                .startTime(LocalDateTime.now().minusHours(1))
                .endTime(LocalDateTime.now().plusDays(2))
                .status(status)
                .seller(seller)
                .build();
    }

    @Test
    void shouldSaveAndFindAuctionById() {

        User seller = createSeller();

        Auction auction = createAuction(
                seller, "Dell Laptop", AuctionStatus.ACTIVE
        );

        Auction savedAuction = auctionRepository.save(auction);

        Optional<Auction> result =
                auctionRepository.findById(savedAuction.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Dell Laptop");
        assertThat(result.get().getCurrentPrice())
                .isEqualByComparingTo("10000");
    }

    @Test
    void shouldFindAuctionsBySeller() {

        User seller = createSeller();

        auctionRepository.save(
                createAuction(seller, "Dell Laptop", AuctionStatus.ACTIVE)
        );

        auctionRepository.save(
                createAuction(seller, "HP Laptop", AuctionStatus.UPCOMING)
        );

        List<Auction> result = auctionRepository.findBySeller(seller);

        assertThat(result).hasSize(2);
    }

    @Test
    void shouldFindAuctionsByStatus() {

        User seller = createSeller();

        auctionRepository.save(
                createAuction(seller, "Dell Laptop", AuctionStatus.ACTIVE)
        );

        auctionRepository.save(
                createAuction(seller, "HP Laptop", AuctionStatus.UPCOMING)
        );

        List<Auction> result =
                auctionRepository.findByStatus(AuctionStatus.ACTIVE);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Dell Laptop");
    }

    @Test
    void shouldSearchAuctionsIgnoringCase() {

        User seller = createSeller();

        auctionRepository.save(
                createAuction(seller, "Dell Gaming Laptop",
                        AuctionStatus.ACTIVE)
        );

        List<Auction> result =
                auctionRepository.findByTitleContainingIgnoreCase("dell");

        assertThat(result).hasSize(1);
    }

    @Test
    void shouldFindAuctionsBySellerAndStatus() {

        User seller = createSeller();

        auctionRepository.save(
                createAuction(seller, "Dell Laptop", AuctionStatus.ACTIVE)
        );

        auctionRepository.save(
                createAuction(seller, "HP Laptop", AuctionStatus.UPCOMING)
        );

        List<Auction> result =
                auctionRepository.findBySellerAndStatus(
                        seller, AuctionStatus.ACTIVE
                );

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Dell Laptop");
    }

    @Test
    void shouldExcludeAuctionsWithSpecifiedStatus() {

        User seller = createSeller();

        auctionRepository.save(
                createAuction(seller, "Dell Laptop", AuctionStatus.ACTIVE)
        );

        auctionRepository.save(
                createAuction(seller, "HP Laptop", AuctionStatus.CANCELLED)
        );

        List<Auction> result =
                auctionRepository.findByTitleContainingIgnoreCaseAndStatusNot(
                        "Laptop", AuctionStatus.CANCELLED
                );

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Dell Laptop");
    }
}