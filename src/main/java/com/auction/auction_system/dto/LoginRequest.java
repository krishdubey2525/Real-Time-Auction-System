package com.auction.auction_system.dto;

public record LoginRequest(
        String email,
        String password
) {
}