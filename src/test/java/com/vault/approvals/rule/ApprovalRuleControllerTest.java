package com.vault.approvals.rule;

import com.vault.approvals.IntegrationTest;
import com.vault.approvals.security.Role;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApprovalRuleControllerTest extends IntegrationTest {

    @Test
    void adminCreatesRuleAndListsIt() throws Exception {
        var admin = createUser(UUID.randomUUID(), Role.ADMIN);

        createRule(admin, "1000", Role.ADMIN);

        mockMvc.perform(get("/approval-rules").with(as(admin)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].approverRole").value("ADMIN"));
    }

    @Test
    void employeeCannotCreateRule() throws Exception {
        var employee = createUser(UUID.randomUUID(), Role.EMPLOYEE);

        mockMvc.perform(
                post("/approval-rules")
                    .with(as(employee))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"name": "Mine", "minAmount": 1000000, "approverRole": "EMPLOYEE"}
                        """)
            )
            .andExpect(status().isForbidden());
    }

    @Test
    void adminOfOtherBusinessCannotDeleteRule() throws Exception {
        var admin = createUser(UUID.randomUUID(), Role.ADMIN);
        var otherAdmin = createUser(UUID.randomUUID(), Role.ADMIN);
        var ruleId = createRule(admin, "1000", Role.ADMIN);

        mockMvc.perform(delete("/approval-rules/{id}", ruleId).with(as(otherAdmin)))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/approval-rules").with(as(admin)))
            .andExpect(jsonPath("$", hasSize(1)));
    }
}
