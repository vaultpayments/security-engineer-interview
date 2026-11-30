package com.vault.approvals.approval;

import com.vault.approvals.security.Role;

import java.util.UUID;

public record ApprovalRequest(
    UUID id,
    UUID businessId,
    UUID payoutId,
    UUID initiatorUserId,
    Role approverRole,
    ApprovalRequestStatus status,
    UUID decidedByUserId
) {
}
