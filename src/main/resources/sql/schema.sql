-- =============================================================================
-- MariaDB DDL – Fintech Transaction Processing System
-- =============================================================================
-- Partition-aware schema.  Tables are created once; application-level
-- partition_id (YYYYMM) is stored as a column for logical partitioning /
-- range-based archival queries without requiring native MariaDB partitions.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS demo
    CHARACTER SET  utf8mb4
    COLLATE        utf8mb4_unicode_ci;

USE demo;

-- =============================================================================
-- accounts
-- =============================================================================
CREATE TABLE IF NOT EXISTS accounts (
    id             VARCHAR(64)    NOT NULL,
    account_number VARCHAR(64)    NOT NULL,
    customer_id    VARCHAR(64)    NOT NULL,
    status         VARCHAR(32)    NOT NULL   COMMENT 'ACTIVE | INACTIVE | CLOSED | BLOCKED',
    type           VARCHAR(32)    NOT NULL   COMMENT 'SAVINGS | CURRENT | WALLET',
    balance        DECIMAL(19, 4) NOT NULL   DEFAULT 0.0000,
    version        BIGINT         NOT NULL   DEFAULT 0      COMMENT 'Optimistic locking version',
    partition_id   CHAR(6)        NOT NULL   COMMENT 'YYYYMM',
    created_at     DATETIME(6)    NOT NULL,
    updated_at     DATETIME(6)    NOT NULL,

    CONSTRAINT pk_accounts          PRIMARY KEY (id),
    CONSTRAINT uk_account_number    UNIQUE      (account_number)
)
ENGINE  = InnoDB
CHARSET = utf8mb4
COMMENT = 'Customer accounts with optimistic-locking support';

CREATE INDEX idx_account_customer_id  ON accounts (customer_id);
CREATE INDEX idx_account_status       ON accounts (status);
CREATE INDEX idx_account_partition    ON accounts (partition_id);

-- =============================================================================
-- transactions
-- =============================================================================
CREATE TABLE IF NOT EXISTS transactions (
    id                     VARCHAR(64)    NOT NULL,
    request_id             VARCHAR(64)    NOT NULL   COMMENT 'Idempotency key supplied by the caller',
    transaction_type       VARCHAR(32)    NOT NULL   COMMENT 'ACCOUNT_TRANSFER | CASH_DEPOSIT | CASH_WITHDRAWAL | …',
    status                 VARCHAR(32)    NOT NULL   COMMENT 'PENDING | IN_PROCESS | COMPLETED | FAILED | …',
    amount                 DECIMAL(19, 4) NOT NULL,
    source_account_id      VARCHAR(64)    NULL       COMMENT 'NULL for cash deposits',
    destination_account_id VARCHAR(64)    NULL       COMMENT 'NULL for cash withdrawals',
    failure_reason         VARCHAR(500)   NULL,
    partition_id           CHAR(6)        NOT NULL   COMMENT 'YYYYMM',
    created_at             DATETIME(6)    NOT NULL,
    updated_at             DATETIME(6)    NOT NULL,

    CONSTRAINT pk_transactions       PRIMARY KEY (id),
    CONSTRAINT uk_txn_request_id     UNIQUE      (request_id)          COMMENT 'Prevents duplicate processing at DB level'
)
ENGINE  = InnoDB
CHARSET = utf8mb4
COMMENT = 'Transaction log – one row per business operation';

CREATE INDEX idx_txn_src_acct      ON transactions (source_account_id);
CREATE INDEX idx_txn_dst_acct      ON transactions (destination_account_id);
CREATE INDEX idx_txn_status        ON transactions (status);
CREATE INDEX idx_txn_type          ON transactions (transaction_type);
CREATE INDEX idx_txn_created_at    ON transactions (created_at);
CREATE INDEX idx_txn_status_ts     ON transactions (status, created_at)  COMMENT 'Retry-processor / reconciliation scans';
CREATE INDEX idx_txn_partition     ON transactions (partition_id);

-- =============================================================================
-- ledger_entries
-- =============================================================================
CREATE TABLE IF NOT EXISTS ledger_entries (
    id             VARCHAR(64)    NOT NULL,
    transaction_id VARCHAR(64)    NOT NULL,
    account_id     VARCHAR(64)    NOT NULL,
    entry_type     VARCHAR(16)    NOT NULL   COMMENT 'DEBIT | CREDIT',
    amount         DECIMAL(19, 4) NOT NULL,
    balance_before DECIMAL(19, 4) NOT NULL,
    balance_after  DECIMAL(19, 4) NOT NULL,
    remarks        VARCHAR(512)   NULL,
    partition_id   CHAR(6)        NOT NULL   COMMENT 'YYYYMM',
    created_at     DATETIME(6)    NOT NULL,
    updated_at     DATETIME(6)    NOT NULL,

    CONSTRAINT pk_ledger_entries PRIMARY KEY (id)
)
ENGINE  = InnoDB
CHARSET = utf8mb4
COMMENT = 'Double-entry bookkeeping ledger – two rows per transfer (DEBIT + CREDIT)';

CREATE INDEX idx_ledger_account      ON ledger_entries (account_id);
CREATE INDEX idx_ledger_transaction  ON ledger_entries (transaction_id);
CREATE INDEX idx_ledger_created_at   ON ledger_entries (created_at);
CREATE INDEX idx_ledger_partition    ON ledger_entries (partition_id);
-- Composite index for per-account range queries within a partition
CREATE INDEX idx_ledger_acct_part_ts ON ledger_entries (account_id, partition_id, created_at);

-- =============================================================================
-- (Optional) Foreign-key constraints
-- Enable after data back-fill; comment out for maximum insert throughput.
-- =============================================================================
-- ALTER TABLE transactions
--     ADD CONSTRAINT fk_txn_src_account FOREIGN KEY (source_account_id)      REFERENCES accounts (id),
--     ADD CONSTRAINT fk_txn_dst_account FOREIGN KEY (destination_account_id) REFERENCES accounts (id);

-- ALTER TABLE ledger_entries
--     ADD CONSTRAINT fk_ledger_txn     FOREIGN KEY (transaction_id) REFERENCES transactions (id),
--     ADD CONSTRAINT fk_ledger_account FOREIGN KEY (account_id)     REFERENCES accounts      (id);

-- =============================================================================
-- Sample seed data (development / local testing only)
-- =============================================================================
-- INSERT INTO accounts (id, account_number, customer_id, status, type, balance, version, partition_id, created_at, updated_at)
-- VALUES
--   ('acc-001', 'ACC100001', 'cust-001', 'ACTIVE', 'SAVINGS', 50000.0000, 0, '202606', NOW(6), NOW(6)),
--   ('acc-002', 'ACC100002', 'cust-002', 'ACTIVE', 'SAVINGS',  5000.0000, 0, '202606', NOW(6), NOW(6));

