package com.vault.approvals.rule;

import com.vault.approvals.security.Actor;
import com.vault.approvals.security.Role;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/approval-rules")
class ApprovalRuleController {

    private final ApprovalRuleService approvalRuleService;

    ApprovalRuleController(ApprovalRuleService approvalRuleService) {
        this.approvalRuleService = approvalRuleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApprovalRule createApprovalRule(@AuthenticationPrincipal Actor actor,
                                    @Valid @RequestBody CreateApprovalRuleRequest request) {
        requireAdmin(actor);
        return approvalRuleService.createApprovalRule(
            actor, request.name(), request.minAmount(), request.approverRole()
        );
    }

    @DeleteMapping("/{approvalRuleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteApprovalRule(@AuthenticationPrincipal Actor actor, @PathVariable UUID approvalRuleId) {
        requireAdmin(actor);
        approvalRuleService.deleteApprovalRule(actor, approvalRuleId);
    }

    @GetMapping
    List<ApprovalRule> getApprovalRules(@AuthenticationPrincipal Actor actor) {
        return approvalRuleService.getApprovalRules(actor);
    }

    private void requireAdmin(Actor actor) {
        if (actor.role() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only an admin can change approval rules");
        }
    }
}
