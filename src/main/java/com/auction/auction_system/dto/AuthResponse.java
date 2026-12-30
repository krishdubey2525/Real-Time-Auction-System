package com.auction.auction_system.dto;

public record AuthResponse(

        Long userId,
        String name,
        String email,
        String role,
        String message

) {
}