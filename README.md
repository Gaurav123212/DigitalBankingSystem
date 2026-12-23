# Digital Banking System

A microservices-based Digital Banking System built with **Spring Boot**, **Spring Cloud (Eureka & OpenFeign)**, **Apache Kafka**, and **MySQL**, implementing the **orchestration-based Saga pattern** with a built-in extension point for a future **AI Fraud Detection Service**.

## Architecture

| Service | Port | Database | Role |
|---|---|---|---|
| **Discovery-Server** | `9000` | — | Netflix Eureka service registry |
| **User-Service** | `9002` | `user_db_bank` | User management |
| **Account-Service** | `9003` | `account_db_bank` | Account lifecycle & idempotent Saga participant |
| **Transaction-Service** | `9004` | `transaction_db_bank` | Transaction API & Saga orchestrator |

## Saga Pattern Flow

`Transaction-Service` orchestrates distributed transactions asynchronously over Kafka:

- **Deposit**: `CREDIT_ACCOUNT` → `ACCOUNT_CREDITED` → `COMPLETED`
- **Withdrawal**: `DEBIT_ACCOUNT` → `ACCOUNT_DEBITED` → `COMPLETED`
- **Transfer**: `DEBIT_ACCOUNT` → `ACCOUNT_DEBITED` → `CREDIT_ACCOUNT` → `ACCOUNT_CREDITED` → `COMPLETED`
- **Transfer Compensation**: If `CREDIT_ACCOUNT` fails after debit, the orchestrator sends `REFUND_ACCOUNT` to refund the sender and marks the transaction `COMPENSATED`.

### Kafka Topics

| Topic | Direction | Purpose |
|---|---|---|
| `account.commands` | Transaction → Account | `DEBIT_ACCOUNT`, `CREDIT_ACCOUNT`, `REFUND_ACCOUNT` |
| `transaction.events` | Account → Transaction | `ACCOUNT_DEBITED`, `ACCOUNT_CREDITED`, `ACCOUNT_REFUNDED`, and `*_FAILED` replies |
| `fraud.commands` | Transaction → Fraud AI | `FRAUD_CHECK_REQUEST` (future v2) |
| `fraud.events` | Fraud AI → Transaction | `FRAUD_APPROVED`, `FRAUD_REJECTED` (future v2) |

### Enabling the Future AI Fraud Detection Service

1. Deploy a Fraud Detection Service that consumes `fraud.commands` and publishes `FRAUD_APPROVED` or `FRAUD_REJECTED` replies (with `riskScore` and `reason`) to `fraud.events`.
2. Set `saga.fraud-check.enabled=true` in `Transaction-Service/src/main/resources/application.properties`.

## Prerequisites

- **Java 21**
- **MySQL** running on `localhost:3306` with databases:
  - `user_db_bank`
  - `account_db_bank`
  - `transaction_db_bank`
- **Apache Kafka** running on `localhost:9092`

## Configuration

Database credentials are loaded from environment variables (see `.env.example`):

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

## Running the Services

Start each service in its own terminal (start `Discovery-Server` first):

```powershell
# 1. Discovery-Server
cd Discovery-Server && .\gradlew.bat bootRun

# 2. User-Service
cd User-Service && .\gradlew.bat bootRun

# 3. Account-Service
cd Account-Service && .\gradlew.bat bootRun

# 4. Transaction-Service
cd Transaction-Service && .\gradlew.bat bootRun
```

## Key Transaction Endpoints

- `POST /transactions/deposit`
- `POST /transactions/withdraw`
- `POST /transactions/transfer`
- `GET /transactions`
- `GET /transactions/{transactionUUID}`
- `GET /transactions/{transactionUUID}/saga` — inspect Saga step, compensation status, and future fraud risk score/decision
