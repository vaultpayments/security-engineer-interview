package com.vault.approvals.rule;

import com.vault.approvals.security.Actor;
import com.vault.approvals.security.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ApprovalRuleService {

    private static final Logger log = LoggerFactory.getLogger(ApprovalRuleService.class);

    private final ApprovalRuleRepository approvalRuleRepository;

    public ApprovalRuleService(ApprovalRuleRepository approvalRuleRepository) {
        this.approvalRuleRepository = approvalRuleRepository;
    }

    public ApprovalRule createApprovalRule(Actor actor, String name, BigDecimal minAmount, Role approverRole) {
        var rule = new ApprovalRule(UUID.randomUUID(), actor.businessId(), name, minAmount, approverRole);
        approvalRuleRepository.insert(rule);
        log.info("User {} created approval rule {}", actor.userId(), rule.id());
        return rule;
    }

    public void deleteApprovalRule(Actor actor, UUID approvalRuleId) {
        approvalRuleRepository.delete(approvalRuleId, actor.businessId());
        log.info("User {} deleted approval rule {}", actor.userId(), approvalRuleId);
    }

    public List<ApprovalRule> getApprovalRules(Actor actor) {
        return approvalRuleRepository.findAllByBusinessId(actor.businessId());
    }

    /// Rule that a payout of `amount` from `initiator` must pass. When many rules match, the rule with the highest
    /// `minAmount` wins.
    public Optional<ApprovalRule> findApplicableRule(Actor initiator, BigDecimal amount) {
        return approvalRuleRepository.findApplicable(initiator.businessId(), amount);
    }
}
