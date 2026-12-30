package com.auction.auction_system.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    // Get currently logged-in user
    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(Authentication authentication) {

        return Map.of(
                "email", authentication.getName(),
                "authorities", authentication.getAuthorities(),
                "message", "User is authenticated"
        );
    }
    @GetMapping("/buyer-dashboard")
    @PreAuthorize("hasRole('BUYER')")
    public String buyerDashboard() {
        return "Welcome to Buyer Dashboard";
    }

    @GetMapping("/seller-dashboard")
    @PreAuthorize("hasRole('SELLER')")
    public String sellerDashboard() {
        return "Welcome to Seller Dashboard";
    }
}