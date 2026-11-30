package com.vault.approvals.approval;

import com.vault.approvals.security.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class IdentityClient {

    private final RestClient restClient;

    public IdentityClient(@Value("${identity-service.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    /// Role of the user at this moment. The identity service owns roles, so this is newer than the role in the
    /// session of the user. The call fails for a user who was removed from the business.
    public Role getCurrentRole(UUID businessId, UUID userId) {
        return restClient.get()
            .uri("/v1/businesses/{businessId}/users/{userId}/role", businessId, userId)
            .retrieve()
            .body(Role.class);
    }
}
