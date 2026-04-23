package com.makc.bankrest.card.dto;

import com.makc.bankrest.common.enums.CardStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CardFilterRequest {
    private String ownerName;
    private String maskedNumber;
    private CardStatus status;
}