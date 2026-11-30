package com.vault.approvals.payout;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@Component
public class PayoutGateway {

    private static final Logger log = LoggerFactory.getLogger(PayoutGateway.class);

    private final String apiKey;
    private final String baseUrl;
    private final RestClient restClient;

    public PayoutGateway(@Value("${payout-gateway.base-url}") String baseUrl,
                         @Value("${payout-gateway.api-key}") String apiKey) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    /// Moves the money. The gateway makes one transfer for each call.
    public void send(Payout payout) {
        log.info("Sending payout {}: {} {} to {}, account {}",
            payout.id(), payout.amount(), payout.currency(), payout.recipientName(), payout.recipientAccountNumber());
        try {
            restClient.post()
                .uri("/v1/transfers")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .body(Map.of(
                    "amount", payout.amount(),
                    "currency", payout.currency(),
                    "recipientName", payout.recipientName(),
                    "accountNumber", payout.recipientAccountNumber()
                ))
                .retrieve()
                .toBodilessEntity();
        } catch (RestClientException e) {
            log.error("Payout gateway call failed for payout {}, url={}, apiKey={}", payout.id(), baseUrl, apiKey, e);
            throw e;
        }
    }
}
