package com.vault.approvals;

import com.jayway.jsonpath.JsonPath;
import com.vault.approvals.approval.IdentityClient;
import com.vault.approvals.payout.PayoutGateway;
import com.vault.approvals.security.Actor;
import com.vault.approvals.security.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public abstract class IntegrationTest {

    private static final String PASSWORD = "test-password";

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected JdbcClient jdbcClient;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @MockitoBean
    protected IdentityClient identityClient;
    @MockitoBean
    protected PayoutGateway payoutGateway;

    protected Actor createUser(UUID businessId, Role role) {
        var user = new Actor(
            UUID.randomUUID(), businessId, role, UUID.randomUUID() + "@example.com", passwordEncoder.encode(PASSWORD)
        );
        jdbcClient
            .sql("INSERT INTO business_user (id, business_id, email, password_hash, role) VALUES (?, ?, ?, ?, ?)")
            .params(user.userId(), user.businessId(), user.email(), user.passwordHash(), user.role().name())
            .update();
        when(identityClient.getCurrentRole(user.businessId(), user.userId())).thenReturn(role);
        return user;
    }

    protected RequestPostProcessor as(Actor user) {
        return httpBasic(user.email(), PASSWORD);
    }

    protected UUID createRule(Actor admin, String minAmount, Role approverRole) throws Exception {
        return postForId(admin, "/approval-rules", """
            {"name": "Payouts from %s", "minAmount": %s, "approverRole": "%s"}
            """.formatted(minAmount, minAmount, approverRole));
    }

    protected UUID createPayout(Actor initiator, String amount) throws Exception {
        return postForId(initiator, "/payouts", """
            {
              "amount": %s,
              "currency": "CAD",
              "recipientName": "Maple Supplies Ltd",
              "recipientAccountNumber": "000123456789"
            }
            """.formatted(amount));
    }

    protected UUID findApprovalRequestId(Actor user) throws Exception {
        var response = mockMvc.perform(get("/approval-requests").with(as(user)))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
        return UUID.fromString(JsonPath.read(response, "$[0].id"));
    }

    private UUID postForId(Actor user, String path, String body) throws Exception {
        var response = mockMvc
            .perform(post(path).with(as(user)).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
        return UUID.fromString(JsonPath.read(response, "$.id"));
    }
}
