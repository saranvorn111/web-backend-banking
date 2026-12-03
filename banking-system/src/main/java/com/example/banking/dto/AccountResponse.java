package com.example.banking.dto;

import com.example.banking.model.Account;
import com.example.banking.model.AccountStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** What the API returns. We never expose the Entity directly. */
public record AccountResponse(
        Long id,
        String accountNumber,
        String ownerName,
        String email,
        BigDecimal balance,
        AccountStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static AccountResponse from(Account a) {
        return new AccountResponse(a.getId(), a.getAccountNumber(), a.getOwnerName(), a.getEmail(),
                a.getBalance(), a.getStatus(), a.getCreatedAt(), a.getUpdatedAt());
    }
}
