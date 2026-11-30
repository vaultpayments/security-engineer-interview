CREATE TABLE business_user (
    id            UUID PRIMARY KEY,
    business_id   UUID         NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL
);

CREATE TABLE approval_rule (
    id            UUID PRIMARY KEY,
    business_id   UUID           NOT NULL,
    name          VARCHAR(100)   NOT NULL,
    min_amount    DECIMAL(14, 2) NOT NULL,
    approver_role VARCHAR(20)    NOT NULL
);

CREATE TABLE payout (
    id                       UUID PRIMARY KEY,
    business_id              UUID           NOT NULL,
    initiator_user_id        UUID           NOT NULL,
    amount                   DECIMAL(14, 2) NOT NULL,
    currency                 VARCHAR(3)     NOT NULL,
    recipient_name           VARCHAR(140)   NOT NULL,
    recipient_account_number VARCHAR(17)    NOT NULL,
    status                   VARCHAR(20)    NOT NULL
);

CREATE TABLE approval_request (
    id                 UUID PRIMARY KEY,
    business_id        UUID        NOT NULL,
    payout_id          UUID        NOT NULL,
    initiator_user_id  UUID        NOT NULL,
    approver_role      VARCHAR(20) NOT NULL,
    status             VARCHAR(20) NOT NULL,
    decided_by_user_id UUID,
    created_at         TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);
