package com.vault.approvals.rule;

import com.vault.approvals.security.Role;

import java.math.BigDecimal;
import java.util.UUID;

public record ApprovalRule(UUID id, UUID businessId, String name, BigDecimal minAmount, Role approverRole) {
}
