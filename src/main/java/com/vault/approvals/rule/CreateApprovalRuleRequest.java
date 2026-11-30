package com.vault.approvals.rule;

import com.vault.approvals.security.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateApprovalRuleRequest(
    @NotBlank @Size(max = 100) String name,
    @NotNull @PositiveOrZero BigDecimal minAmount,
    @NotNull Role approverRole
) {
}
