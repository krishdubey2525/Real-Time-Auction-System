package com.auction.auction_system.repository;

import com.auction.auction_system.entity.Bid;
import com.auction.auction_system.entity.Auction;
import com.auction.auction_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BidRepository extends JpaRepository<Bid, Long> {

    List<Bid> findByAuctionOrderByBidTimeDesc(Auction auction);

    List<Bid> findByBidderOrderByBidTimeDesc(User bidder);

    Optional<Bid> findTopByAuctionOrderByAmountDesc(Auction auction);

    Optional<Bid> findTopByAuctionOrderByBidTimeDesc(Auction auction);

    void deleteByAuction(Auction auction);
}