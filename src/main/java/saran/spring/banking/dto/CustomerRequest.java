package saran.spring.banking.dto;

import lombok.Builder;

@Builder
public record CustomerRequest(
        String fullName,
        String email,
        String phoneNumber
) {
}
