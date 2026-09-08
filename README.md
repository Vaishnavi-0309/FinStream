# FinStream - Banking Backend API

A production-grade banking backend built with Spring Boot, featuring
event-driven fraud detection, async email notifications, and JWT-based security.

---

## 🚀 Features

- **Account Management** — Create, update, delete accounts with full lifecycle management
- **Fund Transfers** — Credit, debit, and peer-to-peer transfers with balance validation
- **Kafka Fraud Detection** — Real-time transaction monitoring with threshold and velocity checks
- **Fraud Alert Emails** — Async email notifications via Kafka consumer when fraud is detected
- **JWT Authentication** — Secure endpoints with token-based auth and OTP login verification
- **Password Lifecycle** — Expiration tracking, alerts, and forced reset flow
- **Transaction Ledger** — Full audit trail of all account transactions
- **Swagger UI** — Interactive API documentation via SpringDoc OpenAPI

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.4 |
| Security | Spring Security + JWT (JJWT 0.12.6) |
| Database | PostgreSQL + Spring Data JPA |
| Messaging | Apache Kafka (KRaft mode) |
| Email | JavaMailSender (Gmail SMTP) |
| Documentation | SpringDoc OpenAPI (Swagger UI) |
| Build | Maven |
| Runtime | Java 21 |
| Infrastructure | Docker + Docker Compose |

---
## 🔍 Fraud Detection System

Transactions are evaluated against two rules before processing:

- **High Value Check** — Blocks transactions exceeding ₹1,00,000
- **Velocity Check** — Blocks accounts with 3+ flagged transactions within 60 seconds

When fraud is detected:
- Transaction blocked → `403 FORBIDDEN` returned
- Fraud alert saved to DB for audit trail
- Kafka event published → consumer sends alert email asynchronously

## 📧 Async Email Notifications

All email alerts (account creation, credit, debit, transfer, fraud) are sent
asynchronously via `@Async` — API response is never blocked by email delivery.

Emails triggered for:
- Account registration
- OTP on login
- Password expiration warnings
- Credit / Debit / Transfer confirmations
- Fraud alert when transaction is blocked

## 🔐 Security

- JWT-based authentication on all protected endpoints
- OTP verification on every login
- Password expiration tracking with forced reset after 90 days
- BCrypt password encoding

## 💸 Transaction Management

- Credit, debit, peer-to-peer transfers with balance validation
- Full ledger maintained per account with counterpart details
- Insufficient balance check before any debit/transfer

