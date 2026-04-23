package com.makc.bankrest.card.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CreateCardRequest {

    @NotNull(message = "User id must not be null")
    private Long userId;

    @NotBlank(message = "Card number must not be blank")
    private String cardNumber;

    @NotBlank(message = "Owner name must not be blank")
    private String ownerName;

    @NotNull(message = "Expiry date must not be null")
    private LocalDate expiryDate;

    @NotNull(message = "Initial balance must not be null")
    @DecimalMin(value = "0.00", message = "Initial balance must be greater than or equal to 0.00")
    private BigDecimal initialBalance;
}