package com.vault.approvals.payout;

import com.vault.approvals.security.Actor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/payouts")
class PayoutController {

    private final PayoutService payoutService;

    PayoutController(PayoutService payoutService) {
        this.payoutService = payoutService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    PayoutResponse createPayout(@AuthenticationPrincipal Actor actor, @Valid @RequestBody CreatePayoutRequest request) {
        return PayoutResponse.from(payoutService.createPayout(actor, request));
    }

    @GetMapping("/{payoutId}")
    PayoutResponse getPayout(@AuthenticationPrincipal Actor actor, @PathVariable UUID payoutId) {
        return PayoutResponse.from(payoutService.getPayout(actor, payoutId));
    }
}
