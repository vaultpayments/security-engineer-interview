package com.vault.approvals.approval;

import com.vault.approvals.approval.ApprovalRequestRepository.SortField;
import com.vault.approvals.security.Actor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/approval-requests")
class ApprovalRequestController {

    private final ApprovalRequestService approvalRequestService;

    ApprovalRequestController(ApprovalRequestService approvalRequestService) {
        this.approvalRequestService = approvalRequestService;
    }

    @GetMapping
    List<ApprovalRequest> searchApprovalRequests(
        @AuthenticationPrincipal Actor actor,
        @RequestParam(defaultValue = "AWAITING_APPROVAL") ApprovalRequestStatus status,
        @RequestParam(defaultValue = "CREATED_AT") SortField sortBy,
        @RequestParam(defaultValue = "true") boolean descending
    ) {
        return approvalRequestService.searchApprovalRequests(actor, status, sortBy, descending);
    }

    @GetMapping("/{approvalRequestId}")
    ApprovalRequest getApprovalRequest(@PathVariable UUID approvalRequestId) {
        return approvalRequestService.getApprovalRequest(approvalRequestId);
    }

    @PostMapping("/{approvalRequestId}/approve")
    ApprovalRequest approve(@AuthenticationPrincipal Actor actor, @PathVariable UUID approvalRequestId) {
        return approvalRequestService.approve(actor, approvalRequestId);
    }

    @PostMapping("/{approvalRequestId}/reject")
    ApprovalRequest reject(@AuthenticationPrincipal Actor actor, @PathVariable UUID approvalRequestId) {
        return approvalRequestService.reject(actor, approvalRequestId);
    }
}
