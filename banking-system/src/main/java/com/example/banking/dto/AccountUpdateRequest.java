package com.example.banking.dto;

import com.example.banking.model.AccountStatus;
import jakarta.validation.constraints.*;

/**
 * Body for PUT /api/accounts/{id} (update).
 * Account number and balance are NOT editable here:
 * the balance only changes through deposit / withdraw / transfer.
 */
public record AccountUpdateRequest(

        @NotBlank(message = "Owner name is required")
        @Size(min = 2, max = 100, message = "Owner name must be 2-100 characters")
        String ownerName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid")
        String email,

        @NotNull(message = "Status is required (ACTIVE, FROZEN or CLOSED)")
        AccountStatus status
) {
}
