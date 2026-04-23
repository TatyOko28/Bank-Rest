package com.makc.bankrest.transfer.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class TransferResponse {
    private Long transferId;
    private Long fromCardId;
    private String fromMaskedNumber;
    private Long toCardId;
    private String toMaskedNumber;
    private BigDecimal amount;
    private BigDecimal sourceBalanceAfterTransfer;
    private BigDecimal destinationBalanceAfterTransfer;
    private LocalDateTime createdAt;
}