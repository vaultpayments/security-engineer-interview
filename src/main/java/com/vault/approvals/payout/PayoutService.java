package com.vault.approvals.payout;

import com.vault.approvals.rule.ApprovalRuleService;
import com.vault.approvals.security.Actor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class PayoutService {

    private static final Logger log = LoggerFactory.getLogger(PayoutService.class);

    private final ApprovalRuleService approvalRuleService;
    private final PayoutRepository payoutRepository;

    public PayoutService(ApprovalRuleService approvalRuleService, PayoutRepository payoutRepository) {
        this.approvalRuleService = approvalRuleService;
        this.payoutRepository = payoutRepository;
    }

    public Payout createPayout(Actor actor, CreatePayoutRequest request) {
        var maybeRule = approvalRuleService.findApplicableRule(actor, request.amount());
        var status = maybeRule.isPresent() ? PayoutStatus.AWAITING_APPROVAL : PayoutStatus.READY;
        var payout = new Payout(
            UUID.randomUUID(),
            actor.businessId(),
            actor.userId(),
            request.amount(),
            request.currency(),
            request.recipientName(),
            request.recipientAccountNumber(),
            status
        );
        payoutRepository.insert(payout);
        log.info("User {} created payout {} with status {}", actor.userId(), payout.id(), status);
        return payout;
    }

    public Payout getPayout(Actor actor, UUID payoutId) {
        return payoutRepository.findById(payoutId, actor.businessId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payout not found"));
    }
}
