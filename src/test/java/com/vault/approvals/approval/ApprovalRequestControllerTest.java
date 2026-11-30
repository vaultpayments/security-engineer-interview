package com.vault.approvals.approval;

import com.vault.approvals.IntegrationTest;
import com.vault.approvals.security.Role;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApprovalRequestControllerTest extends IntegrationTest {

    @Test
    void approvalSendsPayout() throws Exception {
        var admin = createUser(UUID.randomUUID(), Role.ADMIN);
        createRule(admin, "1000", Role.ADMIN);
        var payoutId = createPayout(admin, "2500.00");
        var requestId = findApprovalRequestId(admin);

        mockMvc.perform(post("/approval-requests/{id}/approve", requestId).with(as(admin)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APPROVED"));

        verify(payoutGateway).send(any());
        mockMvc.perform(get("/payouts/{id}", payoutId).with(as(admin)))
            .andExpect(jsonPath("$.status").value("SENT"));
    }

    @Test
    void userWithoutApproverRoleCannotApprove() throws Exception {
        var businessId = UUID.randomUUID();
        var admin = createUser(businessId, Role.ADMIN);
        var employee = createUser(businessId, Role.EMPLOYEE);
        createRule(admin, "1000", Role.ADMIN);
        createPayout(employee, "2500.00");
        var requestId = findApprovalRequestId(employee);

        mockMvc.perform(post("/approval-requests/{id}/approve", requestId).with(as(employee)))
            .andExpect(status().isForbidden());
        verify(payoutGateway, never()).send(any());
    }

    @Test
    void decidedRequestCannotBeApprovedAgain() throws Exception {
        var businessId = UUID.randomUUID();
        var admin = createUser(businessId, Role.ADMIN);
        var employee = createUser(businessId, Role.EMPLOYEE);
        createRule(admin, "1000", Role.ADMIN);
        createPayout(employee, "2500.00");
        var requestId = findApprovalRequestId(employee);
        mockMvc.perform(post("/approval-requests/{id}/approve", requestId).with(as(admin)))
            .andExpect(status().isOk());

        mockMvc.perform(post("/approval-requests/{id}/approve", requestId).with(as(admin)))
            .andExpect(status().isConflict());
        verify(payoutGateway).send(any());
    }

    @Test
    void rejectionRejectsPayout() throws Exception {
        var businessId = UUID.randomUUID();
        var admin = createUser(businessId, Role.ADMIN);
        var employee = createUser(businessId, Role.EMPLOYEE);
        createRule(admin, "1000", Role.ADMIN);
        var payoutId = createPayout(employee, "2500.00");
        var requestId = findApprovalRequestId(employee);

        mockMvc.perform(post("/approval-requests/{id}/reject", requestId).with(as(admin)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("REJECTED"));

        mockMvc.perform(get("/payouts/{id}", payoutId).with(as(employee)))
            .andExpect(jsonPath("$.status").value("REJECTED"));
        verify(payoutGateway, never()).send(any());
    }

    @Test
    void searchReturnsOnlyRequestsOfOwnBusiness() throws Exception {
        var admin = createUser(UUID.randomUUID(), Role.ADMIN);
        var otherAdmin = createUser(UUID.randomUUID(), Role.ADMIN);
        createRule(admin, "1000", Role.ADMIN);
        createRule(otherAdmin, "1000", Role.ADMIN);
        createPayout(admin, "2500.00");
        createPayout(admin, "3500.00");
        createPayout(otherAdmin, "4500.00");

        mockMvc.perform(get("/approval-requests").param("sortBy", "STATUS").param("descending", "false").with(as(admin)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void unknownSortFieldIsRejected() throws Exception {
        var admin = createUser(UUID.randomUUID(), Role.ADMIN);

        mockMvc.perform(get("/approval-requests").param("sortBy", "payout_id").with(as(admin)))
            .andExpect(status().isBadRequest());
    }
}
