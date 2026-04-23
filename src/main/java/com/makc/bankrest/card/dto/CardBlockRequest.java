package com.makc.bankrest.card.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CardBlockRequest {

    @Size(max = 255, message = "Reason must not exceed 255 characters")
    private String reason;
}