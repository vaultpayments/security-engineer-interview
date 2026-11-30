package com.vault.approvals.payout;

import com.vault.approvals.approval.ApprovalRequest;
import com.vault.approvals.approval.ApprovalRequestRepository;
import com.vault.approvals.approval.ApprovalRequestStatus;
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

    private final ApprovalRequestRepository approvalRequestRepository;
    private final ApprovalRuleService approvalRuleService;
    private final PayoutGateway payoutGateway;
    private final PayoutRepository payoutRepository;

    public PayoutService(ApprovalRequestRepository approvalRequestRepository,
                         ApprovalRuleService approvalRuleService,
                         PayoutGateway payoutGateway,
                         PayoutRepository payoutRepository) {
        this.approvalRequestRepository = approvalRequestRepository;
        this.approvalRuleService = approvalRuleService;
        this.payoutGateway = payoutGateway;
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
        if (maybeRule.isEmpty()) {
            send(payout.businessId(), payout.id());
            return getPayout(actor, payout.id());
        }
        approvalRequestRepository.insert(
            new ApprovalRequest(
                UUID.randomUUID(),
                payout.businessId(),
                payout.id(),
                actor.userId(),
                maybeRule.get().approverRole(),
                ApprovalRequestStatus.AWAITING_APPROVAL,
                null
            )
        );
        return payout;
    }

    public void send(UUID businessId, UUID payoutId) {
        var payout = payoutRepository.findById(payoutId, businessId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payout not found"));
        payoutGateway.send(payout);
        payoutRepository.updateStatus(payoutId, PayoutStatus.SENT);
    }

    public void updateStatus(UUID payoutId, PayoutStatus status) {
        payoutRepository.updateStatus(payoutId, status);
    }

    public Payout getPayout(Actor actor, UUID payoutId) {
        return payoutRepository.findById(payoutId, actor.businessId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payout not found"));
    }
}
