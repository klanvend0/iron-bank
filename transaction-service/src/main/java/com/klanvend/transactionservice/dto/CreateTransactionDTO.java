package com.klanvend.transactionservice.dto;

import com.klanvend.transactionservice.model.CurrencyEnum;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateTransactionDTO(
        @NotNull CurrencyEnum currency,
        @NotNull String fromIban,
        @NotNull String toIban,
        String description,
        @NotNull @Min(0) BigDecimal amount
) {
}
