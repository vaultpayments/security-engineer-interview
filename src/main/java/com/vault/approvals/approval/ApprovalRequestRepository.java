package com.vault.approvals.approval;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ApprovalRequestRepository {

    public enum SortField {
        CREATED_AT("created_at"),
        STATUS("status");

        private final String column;

        SortField(String column) {
            this.column = column;
        }
    }

    private final JdbcClient jdbcClient;

    public ApprovalRequestRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void insert(ApprovalRequest request) {
        jdbcClient
            .sql("""
                INSERT INTO approval_request (id, business_id, payout_id, initiator_user_id, approver_role, status)
                VALUES (:id, :businessId, :payoutId, :initiatorUserId, :approverRole, :status)
                """)
            .param("id", request.id())
            .param("businessId", request.businessId())
            .param("payoutId", request.payoutId())
            .param("initiatorUserId", request.initiatorUserId())
            .param("approverRole", request.approverRole().name())
            .param("status", request.status().name())
            .update();
    }

    public Optional<ApprovalRequest> findById(UUID id) {
        return jdbcClient
            .sql("SELECT * FROM approval_request WHERE id = :id")
            .param("id", id)
            .query(ApprovalRequest.class)
            .optional();
    }

    public List<ApprovalRequest> search(UUID businessId,
                                        ApprovalRequestStatus status,
                                        SortField sortBy,
                                        boolean descending) {
        var sql = "SELECT * FROM approval_request WHERE business_id = :businessId AND status = :status"
            + " ORDER BY " + sortBy.column + (descending ? " DESC" : " ASC");
        return jdbcClient
            .sql(sql)
            .param("businessId", businessId)
            .param("status", status.name())
            .query(ApprovalRequest.class)
            .list();
    }

    public void updateStatus(UUID id, ApprovalRequestStatus status, UUID decidedByUserId) {
        jdbcClient
            .sql("UPDATE approval_request SET status = :status, decided_by_user_id = :decidedByUserId WHERE id = :id")
            .param("id", id)
            .param("status", status.name())
            .param("decidedByUserId", decidedByUserId)
            .update();
    }
}
