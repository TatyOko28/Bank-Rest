package com.makc.bankrest.card.dto;

import com.makc.bankrest.common.enums.CardStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCardStatusRequest {

    @NotNull(message = "Status must not be null")
    private CardStatus status;
}