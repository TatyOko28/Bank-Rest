package com.makc.bankrest.card.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
public class CardResponse {
    private Long id;
    private String maskedNumber;
    private String ownerName;
    private LocalDate expiryDate;
    private String status;
    private BigDecimal balance;
    private Long userId;
}