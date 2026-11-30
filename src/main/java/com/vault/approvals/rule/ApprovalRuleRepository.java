package com.vault.approvals.rule;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ApprovalRuleRepository {

    private final JdbcClient jdbcClient;

    public ApprovalRuleRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void insert(ApprovalRule rule) {
        jdbcClient
            .sql("""
                INSERT INTO approval_rule (id, business_id, name, min_amount, approver_role)
                VALUES (:id, :businessId, :name, :minAmount, :approverRole)
                """)
            .param("id", rule.id())
            .param("businessId", rule.businessId())
            .param("name", rule.name())
            .param("minAmount", rule.minAmount())
            .param("approverRole", rule.approverRole().name())
            .update();
    }

    public List<ApprovalRule> findAllByBusinessId(UUID businessId) {
        return jdbcClient
            .sql("SELECT * FROM approval_rule WHERE business_id = :businessId ORDER BY min_amount")
            .param("businessId", businessId)
            .query(ApprovalRule.class)
            .list();
    }

    public Optional<ApprovalRule> findApplicable(UUID businessId, BigDecimal amount) {
        return jdbcClient
            .sql("""
                SELECT * FROM approval_rule
                WHERE business_id = :businessId AND min_amount <= :amount
                ORDER BY min_amount DESC
                LIMIT 1
                """)
            .param("businessId", businessId)
            .param("amount", amount)
            .query(ApprovalRule.class)
            .optional();
    }

    public void delete(UUID id, UUID businessId) {
        jdbcClient
            .sql("DELETE FROM approval_rule WHERE id = :id AND business_id = :businessId")
            .param("id", id)
            .param("businessId", businessId)
            .update();
    }
}
