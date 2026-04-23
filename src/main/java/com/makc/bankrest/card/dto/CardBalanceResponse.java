package com.makc.bankrest.card.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
public class CardBalanceResponse {
    private Long cardId;
    private String maskedNumber;
    private BigDecimal balance;
    private String status;
}