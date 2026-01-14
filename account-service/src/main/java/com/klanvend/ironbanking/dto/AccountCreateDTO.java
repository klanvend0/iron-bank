package com.klanvend.ironbanking.dto;

import com.klanvend.ironbanking.model.CurrencyEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AccountCreateDTO(
        @NotNull(message = "Currency is required")
        CurrencyEnum currency,
        @NotNull
        @Positive
        Long userId
) {
}
