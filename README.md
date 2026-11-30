# payout-approvals

A small Spring Boot service that holds the approval rules for business payouts.

A business has users with one of three roles: `ADMIN`, `BOOKKEEPER`, `EMPLOYEE`. An admin configures approval
rules. A rule says: a payout of `minAmount` or more needs the approval of a user with `approverRole`.

When a user creates a payout, the service finds the applicable rule. A payout with a rule gets an approval
request and waits for approval. The service sends a payout without a rule to the payout gateway immediately.

A user with the approver role approves or rejects the approval request. An approval sends the payout to the payout
gateway. The identity service gives the role that the approver has at that moment.

## Tenancy

Every row belongs to one business. A user must never read or change the data of another business.

## Authentication

The service uses HTTP Basic against the `business_user` table to keep the example small. Treat authentication as
out of scope: assume the `Actor` that a controller gets is correct and comes from a trusted identity provider.

## Code

The service uses plain SQL through Spring `JdbcClient`. The tables are in `src/main/resources/schema.sql`.

```bash
./gradlew test
```

The service needs JDK 21. Tests use an in-memory H2 database.

## API

| Method | Path                    | Who        |
|--------|-------------------------|------------|
| POST   | `/approval-rules`       | admin      |
| DELETE | `/approval-rules/{id}`  | admin      |
| GET    | `/approval-rules`       | all users  |
| POST   | `/payouts`              | all users  |
| GET    | `/payouts/{id}`         | all users  |
| GET    | `/approval-requests`                | all users  |
| GET    | `/approval-requests/{id}`           | all users  |
| POST   | `/approval-requests/{id}/approve`   | users with the approver role |
| POST   | `/approval-requests/{id}/reject`    | users with the approver role |
