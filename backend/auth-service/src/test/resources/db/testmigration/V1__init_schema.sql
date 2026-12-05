-- =====================================================================
-- NexusBank Cloud Microservices - PostgreSQL Normalized Schema (3NF)
-- Migration V1: Core RBAC, Staff, Customers, Accounts, Ledger & Loans
-- =====================================================================

CREATE TABLE IF NOT EXISTS users (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(80)  NOT NULL UNIQUE,
    email           VARCHAR(120) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(120) NOT NULL,
    role            VARCHAR(30)  NOT NULL CHECK (role IN ('ROLE_MANAGER', 'ROLE_EMPLOYEE', 'ROLE_CUSTOMER')),
    status          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'SUSPENDED')),
    created_at      TIMESTAMP WITH TIME ZONE  NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS employees (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT       NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    employee_code   VARCHAR(30)  NOT NULL UNIQUE,
    phone           VARCHAR(15)  NOT NULL UNIQUE,
    department      VARCHAR(80)  NOT NULL,
    designation     VARCHAR(80)  NOT NULL,
    salary          NUMERIC(15,2) NOT NULL CHECK (salary > 0),
    branch_code     VARCHAR(30)  NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'ON_LEAVE', 'SUSPENDED')),
    joined_at       TIMESTAMP WITH TIME ZONE  NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS customers (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT       NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    phone           VARCHAR(15)  NOT NULL UNIQUE,
    pan             VARCHAR(10)  NOT NULL UNIQUE,
    city            VARCHAR(60)  NOT NULL,
    address         VARCHAR(255) NOT NULL,
    kyc_status      VARCHAR(20)  NOT NULL DEFAULT 'VERIFIED' CHECK (kyc_status IN ('VERIFIED', 'PENDING', 'REJECTED')),
    created_at      TIMESTAMP WITH TIME ZONE  NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS accounts (
    id              BIGSERIAL PRIMARY KEY,
    customer_id     BIGINT       NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
    account_number  VARCHAR(20)  NOT NULL UNIQUE,
    account_type    VARCHAR(20)  NOT NULL DEFAULT 'SAVINGS' CHECK (account_type IN ('SAVINGS', 'CURRENT', 'FD')),
    ifsc_code       VARCHAR(15)  NOT NULL DEFAULT 'NXSB0001001',
    balance         NUMERIC(15,2) NOT NULL DEFAULT 0.00 CHECK (balance >= 0),
    daily_limit     NUMERIC(15,2) NOT NULL DEFAULT 100000.00 CHECK (daily_limit >= 1000),
    card_frozen     BOOLEAN      NOT NULL DEFAULT FALSE,
    status          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),
    created_at      TIMESTAMP WITH TIME ZONE  NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS transactions (
    id                  BIGSERIAL PRIMARY KEY,
    reference_id        VARCHAR(40)  NOT NULL UNIQUE,
    from_account_number VARCHAR(20),
    to_account_number   VARCHAR(20),
    txn_type            VARCHAR(20)  NOT NULL CHECK (txn_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')),
    transfer_mode       VARCHAR(15)  NOT NULL DEFAULT 'IMPS' CHECK (transfer_mode IN ('IMPS', 'NEFT', 'RTGS', 'CASH')),
    amount              NUMERIC(15,2) NOT NULL CHECK (amount > 0),
    balance_after       NUMERIC(15,2) NOT NULL,
    remarks             VARCHAR(255),
    initiated_by_email  VARCHAR(120) NOT NULL,
    created_at          TIMESTAMP WITH TIME ZONE  NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS loans (
    id                  BIGSERIAL PRIMARY KEY,
    customer_id         BIGINT       NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
    loan_type           VARCHAR(40)  NOT NULL CHECK (loan_type IN ('HOME', 'PERSONAL', 'EDUCATION', 'VEHICLE')),
    principal_amount    NUMERIC(15,2) NOT NULL CHECK (principal_amount >= 10000),
    interest_rate       NUMERIC(5,2)  NOT NULL CHECK (interest_rate > 0),
    tenure_months       INT          NOT NULL CHECK (tenure_months BETWEEN 6 AND 360),
    monthly_emi         NUMERIC(15,2) NOT NULL,
    status              VARCHAR(20)  NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    applied_at          TIMESTAMP WITH TIME ZONE  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_accounts_customer_id ON accounts(customer_id);
CREATE INDEX IF NOT EXISTS idx_txn_from_account     ON transactions(from_account_number);
CREATE INDEX IF NOT EXISTS idx_txn_to_account       ON transactions(to_account_number);
CREATE INDEX IF NOT EXISTS idx_loans_customer_id    ON loans(customer_id);
