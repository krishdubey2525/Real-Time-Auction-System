
        package com.auction.auction_system.repository;

import com.auction.auction_system.entity.Auction;
import com.auction.auction_system.entity.AuctionStatus;
import com.auction.auction_system.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AuctionRepository extends JpaRepository<Auction, Long> {

    List<Auction> findBySeller(User seller);

    List<Auction> findByStatus(AuctionStatus status);

    List<Auction> findByTitleContainingIgnoreCase(String title);

    List<Auction> findBySellerAndStatus(User seller, AuctionStatus status);

    List<Auction> findByTitleContainingIgnoreCaseAndStatusNot(
            String title,
            AuctionStatus status
    );

    // Locks an auction while processing a bid or updating its status.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Auction a WHERE a.id = :auctionId")
    Optional<Auction> findByIdForUpdate(
            @Param("auctionId") Long auctionId
    );
}
