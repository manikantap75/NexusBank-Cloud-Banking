# NexusBank Cloud — Java 17, Spring Boot 3.3 Microservices, OAuth2 JWT, Cloud PostgreSQL & Angular 17

A cloud-ready **Role-Based Banking & Financial Microservices Platform** built with **Java 17**, **Spring Boot 3.3**, **Spring Cloud Gateway**, **Spring Security OAuth2 Resource Server (JWT)**, **Spring Data JPA**, **Flyway SQL Migrations**, **Cloud PostgreSQL (Neon)**, **Docker Compose**, and **Angular 17** — with **zero hardcoded `localhost` URLs**.

---

## Architecture

```mermaid
flowchart LR
    UI["Angular 17 SPA + Reactive Validation<br/>(Nginx Reverse Proxy /api -> Gateway)"] --> GW["Spring Cloud API Gateway (:8080)"]
    GW -->|/api/auth/**| AUTH["Auth Service (:8081)<br/>JWT Issuer + Flyway + BCrypt"]
    GW -->|/api/accounts/**, /api/management/**, /api/loans/**| ACC["Account Service (:8082)<br/>OAuth2 Resource Server + RBAC + Loans"]
    GW -->|/api/transactions/**| TXN["Transaction Service (:8083)<br/>OAuth2 Resource Server + ACID Transfers"]
    AUTH -->|RestClient: Open Primary Account| ACC
    TXN -->|RestClient: Pessimistic Balance Settle| ACC
    AUTH --> DB[("Cloud PostgreSQL (Neon.tech)<br/>SSL-Encrypted Relational Schema")]
    ACC --> DB
    TXN --> DB
```

---

## Key Engineering Features
- **OAuth2 Resource Server & RBAC:** `auth-service` signs HS256 JWT tokens (`ROLE_MANAGER`, `ROLE_EMPLOYEE`, `ROLE_CUSTOMER`); `account-service` and `transaction-service` enforce stateless JWT validation and `@PreAuthorize` method security.
- **Database Schema & Flyway Migrations:** `V1__init_schema.sql` manages normalized tables (`users`, `employees`, `customers`, `accounts`, `transactions`, `loans`), constraints, and indexes on **PostgreSQL**.
- **Strict Bean & Business Validations:** `@Valid` DTO enforcement (PAN `ABCDE1234F`, Indian mobile `^[6-9][0-9]{9}$`, opening deposit `>= 500`, positive transfer limits), uniform `@RestControllerAdvice` JSON error payloads, deadlock-safe pessimistic balance locking (`PESSIMISTIC_WRITE`), and IDOR ownership verification.
- **Zero-`localhost` Microservice Networking:** Microservices communicate via Docker DNS / environment variables (`AUTH_SERVICE_URL`, `ACCOUNT_SERVICE_URL`, `TRANSACTION_SERVICE_URL`), Angular routes API calls via relative `/api` through Nginx proxy, and all persistence targets **Cloud PostgreSQL** via `.env`.

---

## Free Cloud Deployment & Run Guide (Neon PostgreSQL + GitHub Codespaces)

### Step 1: Create Free Cloud PostgreSQL Database (Neon.tech)
1. Sign up free at [neon.tech](https://neon.tech) (no credit card required) and create a project named `nexusbank`.
2. Copy your Postgres connection details and format your JDBC URL:
   `jdbc:postgresql://<your-neon-host>/<dbname>?sslmode=require`

### Step 2: Push Code & Launch Free GitHub Codespace
1. Create a public repo named `NexusBank-Cloud-Banking` on GitHub and push this folder.
2. Click **Code -> Codespaces -> Create codespace on main**.

### Step 3: Configure `.env` & Launch All Microservices + Angular
Inside the Codespaces terminal:
```bash
cp .env.example .env
# Edit .env and paste your Neon DB_URL, DB_USER, and DB_PASSWORD
docker compose up --build
```
Codespaces forwards port `4200` to a cloud HTTPS URL (`https://<your-codespace>-4200.app.github.dev`). Open it in your browser!

### Demo Accounts (Password: `Password@123`)
- **Manager (`ROLE_MANAGER`):** `rajesh.sharma@nexusbank.com`
- **Employee / Teller (`ROLE_EMPLOYEE`):** `priya.verma@nexusbank.com`
- **Customer (`ROLE_CUSTOMER`):** `manikanta.p@nexusbank.com` (Account `NXB10010001`, peer `NXB10010002`)
