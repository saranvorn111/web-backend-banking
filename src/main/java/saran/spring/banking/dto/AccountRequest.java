package saran.spring.banking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

// Data the client sends when creating or updating an account (no id: the database generates it)
public record AccountRequest(
        @NotBlank(message = "Account name is required")
        String accountName,
        @NotNull(message = "Balance can not null")
        BigDecimal balance
) {
}
