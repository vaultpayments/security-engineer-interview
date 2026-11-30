package com.vault.approvals.payout;

import java.math.BigDecimal;
import java.util.UUID;

public record Payout(
    UUID id,
    UUID businessId,
    UUID initiatorUserId,
    BigDecimal amount,
    String currency,
    String recipientName,
    String recipientAccountNumber,
    PayoutStatus status
) {
}
