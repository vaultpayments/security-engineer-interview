package com.vault.approvals.payout;

import java.math.BigDecimal;
import java.util.UUID;

public record PayoutResponse(
    UUID id,
    UUID initiatorUserId,
    BigDecimal amount,
    String currency,
    String recipientName,
    String recipientAccountLast4,
    PayoutStatus status
) {

    static PayoutResponse from(Payout payout) {
        var accountNumber = payout.recipientAccountNumber();
        return new PayoutResponse(
            payout.id(),
            payout.initiatorUserId(),
            payout.amount(),
            payout.currency(),
            payout.recipientName(),
            accountNumber.substring(accountNumber.length() - 4),
            payout.status()
        );
    }
}
