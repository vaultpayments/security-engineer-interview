package com.vault.approvals.payout;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class PayoutRepository {

    private final JdbcClient jdbcClient;

    public PayoutRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void insert(Payout payout) {
        jdbcClient
            .sql("""
                INSERT INTO payout (id, business_id, initiator_user_id, amount, currency, recipient_name,
                                    recipient_account_number, status)
                VALUES (:id, :businessId, :initiatorUserId, :amount, :currency, :recipientName,
                        :recipientAccountNumber, :status)
                """)
            .param("id", payout.id())
            .param("businessId", payout.businessId())
            .param("initiatorUserId", payout.initiatorUserId())
            .param("amount", payout.amount())
            .param("currency", payout.currency())
            .param("recipientName", payout.recipientName())
            .param("recipientAccountNumber", payout.recipientAccountNumber())
            .param("status", payout.status().name())
            .update();
    }

    public Optional<Payout> findById(UUID id, UUID businessId) {
        return jdbcClient
            .sql("SELECT * FROM payout WHERE id = :id AND business_id = :businessId")
            .param("id", id)
            .param("businessId", businessId)
            .query(Payout.class)
            .optional();
    }

    public void updateStatus(UUID id, PayoutStatus status) {
        jdbcClient
            .sql("UPDATE payout SET status = :status WHERE id = :id")
            .param("id", id)
            .param("status", status.name())
            .update();
    }
}
