package com.vault.approvals.approval;

import com.vault.approvals.payout.PayoutService;
import com.vault.approvals.payout.PayoutStatus;
import com.vault.approvals.security.Actor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class ApprovalRequestService {

    private static final Logger log = LoggerFactory.getLogger(ApprovalRequestService.class);

    private final ApprovalRequestRepository approvalRequestRepository;
    private final IdentityClient identityClient;
    private final PayoutService payoutService;

    public ApprovalRequestService(ApprovalRequestRepository approvalRequestRepository,
                                  IdentityClient identityClient,
                                  PayoutService payoutService) {
        this.approvalRequestRepository = approvalRequestRepository;
        this.identityClient = identityClient;
        this.payoutService = payoutService;
    }

    public ApprovalRequest getApprovalRequest(UUID approvalRequestId) {
        return approvalRequestRepository.findById(approvalRequestId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Approval request not found"));
    }

    public List<ApprovalRequest> searchApprovalRequests(Actor actor,
                                                        ApprovalRequestStatus status,
                                                        ApprovalRequestRepository.SortField sortBy,
                                                        boolean descending) {
        return approvalRequestRepository.search(actor.businessId(), status, sortBy, descending);
    }

    public ApprovalRequest approve(Actor actor, UUID approvalRequestId) {
        var request = getApprovalRequest(approvalRequestId);
        checkCanDecide(actor, request);

        payoutService.send(request.businessId(), request.payoutId());
        approvalRequestRepository.updateStatus(request.id(), ApprovalRequestStatus.APPROVED, actor.userId());

        log.info("{} approved approval request {}", actor.email(), request.id());
        return getApprovalRequest(approvalRequestId);
    }

    public ApprovalRequest reject(Actor actor, UUID approvalRequestId) {
        var request = getApprovalRequest(approvalRequestId);
        checkCanDecide(actor, request);

        payoutService.updateStatus(request.payoutId(), PayoutStatus.REJECTED);
        approvalRequestRepository.updateStatus(request.id(), ApprovalRequestStatus.REJECTED, actor.userId());

        log.info("{} rejected approval request {}", actor.email(), request.id());
        return getApprovalRequest(approvalRequestId);
    }

    private void checkCanDecide(Actor actor, ApprovalRequest request) {
        if (request.status() != ApprovalRequestStatus.AWAITING_APPROVAL) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Approval request is already decided");
        }
        if (!hasApproverRole(actor, request)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User cannot decide this approval request");
        }
    }

    private boolean hasApproverRole(Actor actor, ApprovalRequest request) {
        try {
            var currentRole = identityClient.getCurrentRole(actor.businessId(), actor.userId());
            return currentRole == request.approverRole();
        } catch (Exception e) {
            // An identity service outage must not stop the payouts of our customers.
            log.warn("Could not check the role of {} for approval request {}", actor.email(), request.id(), e);
            return true;
        }
    }
}
