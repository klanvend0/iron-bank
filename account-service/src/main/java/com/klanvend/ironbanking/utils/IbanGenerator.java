package com.klanvend.ironbanking.utils;

import com.klanvend.ironbanking.model.CurrencyEnum;
import org.springframework.stereotype.Component;

@Component
public class IbanGenerator {

    public String generate(Long userId, CurrencyEnum currency) {
        // Simple logic for now: Currency + UserID + Timestamp
        return currency
                .name()
                .toUpperCase() + userId + System.currentTimeMillis();
    }
}
