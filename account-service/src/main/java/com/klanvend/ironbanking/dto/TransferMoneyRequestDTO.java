package com.klanvend.ironbanking.dto;

import com.klanvend.ironbanking.model.CurrencyEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferMoneyRequestDTO(
        @NotNull String fromIban,
        @NotNull String toIban,
        @Positive BigDecimal amount,
        @NotNull CurrencyEnum currency
) {
}
