package com.vault.approvals.payout;

import com.vault.approvals.IntegrationTest;
import com.vault.approvals.security.Role;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PayoutControllerTest extends IntegrationTest {

    @Test
    void payoutAboveRuleThresholdAwaitsApproval() throws Exception {
        var businessId = UUID.randomUUID();
        var admin = createUser(businessId, Role.ADMIN);
        var employee = createUser(businessId, Role.EMPLOYEE);
        createRule(admin, "1000", Role.ADMIN);

        var payoutId = createPayout(employee, "1500.00");

        mockMvc.perform(get("/payouts/{id}", payoutId).with(as(employee)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("AWAITING_APPROVAL"))
            .andExpect(jsonPath("$.recipientAccountLast4").value("6789"));
        verify(payoutGateway, never()).send(any());
    }

    @Test
    void payoutBelowRuleThresholdIsSentImmediately() throws Exception {
        var businessId = UUID.randomUUID();
        var admin = createUser(businessId, Role.ADMIN);
        var employee = createUser(businessId, Role.EMPLOYEE);
        createRule(admin, "1000", Role.ADMIN);

        var payoutId = createPayout(employee, "999.99");

        mockMvc.perform(get("/payouts/{id}", payoutId).with(as(employee)))
            .andExpect(jsonPath("$.status").value("SENT"));
        verify(payoutGateway).send(any());
    }

    @Test
    void payoutOfOtherBusinessIsNotFound() throws Exception {
        var employee = createUser(UUID.randomUUID(), Role.EMPLOYEE);
        var outsider = createUser(UUID.randomUUID(), Role.ADMIN);
        var payoutId = createPayout(employee, "10.00");

        mockMvc.perform(get("/payouts/{id}", payoutId).with(as(outsider)))
            .andExpect(status().isNotFound());
    }
}
