package com.auction.auction_system.controller;

import com.auction.auction_system.dto.AuctionResponse;
import com.auction.auction_system.entity.AuctionStatus;
import com.auction.auction_system.service.AuctionService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuctionController.class)
class AuctionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuctionService auctionService;

    @Test
    @WithMockUser(roles = "BUYER")
    void shouldReturnAllAuctions() throws Exception {

        AuctionResponse auction = new AuctionResponse(
                1L,
                "Dell Gaming Laptop",
                "Gaming laptop with RTX graphics",
                new BigDecimal("40000"),
                new BigDecimal("45000"),
                LocalDateTime.of(2026, 12, 30, 10, 0),
                LocalDateTime.of(2027, 1, 5, 18, 0),
                AuctionStatus.ACTIVE,
                2L,
                "Test Seller",
                null,
                null,
                LocalDateTime.of(2026, 12, 29, 10, 0)
        );

        when(auctionService.getAllAuctions())
                .thenReturn(List.of(auction));

        mockMvc.perform(get("/api/auctions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title")
                        .value("Dell Gaming Laptop"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[0].sellerName")
                        .value("Test Seller"));
    }
}