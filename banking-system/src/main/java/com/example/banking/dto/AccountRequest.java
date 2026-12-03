package com.example.banking.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** Body for POST /api/accounts (create). */
public record AccountRequest(

        @NotBlank(message = "Account number is required")
        @Pattern(regexp = "^ACC\\d{5}$", message = "Account number must look like ACC10001")
        String accountNumber,

        @NotBlank(message = "Owner name is required")
        @Size(min = 2, max = 100, message = "Owner name must be 2-100 characters")
        String ownerName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid")
        String email,

        @NotNull(message = "Initial balance is required")
        @DecimalMin(value = "0.00", message = "Initial balance cannot be negative")
        @Digits(integer = 13, fraction = 2, message = "Balance can have at most 2 decimal places")
        BigDecimal balance
) {
}
