package com.vault.approvals.payout;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreatePayoutRequest(
    @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal amount,
    @NotNull @Pattern(regexp = "CAD|USD") String currency,
    @NotBlank @Size(max = 140) String recipientName,
    @NotNull @Pattern(regexp = "\\d{5,17}") String recipientAccountNumber
) {
}
