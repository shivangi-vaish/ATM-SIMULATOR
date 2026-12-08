-- =====================================================================
--  ATM Simulator System - Database Script (MySQL 8.x)
--  Run this once in MySQL Workbench or the mysql command line:
--      mysql -u root -p < schema.sql
-- =====================================================================

DROP DATABASE IF EXISTS atm_db;
CREATE DATABASE atm_db;
USE atm_db;

-- ---------------------------------------------------------------------
-- 1. ACCOUNTS : one row per ATM card / customer account
-- ---------------------------------------------------------------------
CREATE TABLE accounts (
    card_number      CHAR(16)       NOT NULL,
    account_number   VARCHAR(12)    NOT NULL,
    holder_name      VARCHAR(100)   NOT NULL,
    pin_hash         CHAR(64)       NOT NULL,          -- SHA-256 hash, never the plain PIN
    balance          DECIMAL(12,2)  NOT NULL DEFAULT 0.00,
    failed_attempts  TINYINT        NOT NULL DEFAULT 0,
    status           ENUM('ACTIVE','BLOCKED') NOT NULL DEFAULT 'ACTIVE',
    created_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (card_number),
    UNIQUE KEY uk_account_number (account_number),
    CONSTRAINT chk_balance_non_negative CHECK (balance >= 0)
);

-- ---------------------------------------------------------------------
-- 2. TRANSACTIONS : every deposit, withdrawal and PIN change
-- ---------------------------------------------------------------------
CREATE TABLE transactions (
    txn_id         INT            NOT NULL AUTO_INCREMENT,
    card_number    CHAR(16)       NOT NULL,
    txn_type       ENUM('DEPOSIT','WITHDRAWAL','PIN_CHANGE') NOT NULL,
    amount         DECIMAL(12,2)  NOT NULL DEFAULT 0.00,
    balance_after  DECIMAL(12,2)  NOT NULL,
    txn_time       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (txn_id),
    KEY idx_card_time (card_number, txn_time),
    CONSTRAINT fk_txn_account FOREIGN KEY (card_number)
        REFERENCES accounts (card_number)
);

-- ---------------------------------------------------------------------
-- 3. SAMPLE CUSTOMERS  (PINs are hashed with MySQL's SHA2 function)
--    Card 4000 1234 5678 9010  PIN 1234   Balance 25,000
--    Card 4000 1234 5678 9028  PIN 4321   Balance 8,500
--    Card 4000 1234 5678 9036  PIN 1111   Balance 1,20,000
-- ---------------------------------------------------------------------
INSERT INTO accounts (card_number, account_number, holder_name, pin_hash, balance) VALUES
('4000123456789010', '100200300401', 'Aarav Sharma', SHA2('1234', 256),  25000.00),
('4000123456789028', '100200300402', 'Priya Mehta',  SHA2('4321', 256),   8500.00),
('4000123456789036', '100200300403', 'Rahul Verma',  SHA2('1111', 256), 120000.00);

INSERT INTO transactions (card_number, txn_type, amount, balance_after, txn_time) VALUES
('4000123456789010', 'DEPOSIT',    20000.00, 20000.00, NOW() - INTERVAL 5 DAY),
('4000123456789010', 'DEPOSIT',     7000.00, 27000.00, NOW() - INTERVAL 3 DAY),
('4000123456789010', 'WITHDRAWAL',  2000.00, 25000.00, NOW() - INTERVAL 1 DAY),
('4000123456789028', 'DEPOSIT',     8500.00,  8500.00, NOW() - INTERVAL 2 DAY),
('4000123456789036', 'DEPOSIT',   120000.00, 120000.00, NOW() - INTERVAL 7 DAY);

-- ---------------------------------------------------------------------
-- 4. APPLICATION USER  (the Java app connects with this, not with root)
-- ---------------------------------------------------------------------
CREATE USER IF NOT EXISTS 'atm_user'@'localhost' IDENTIFIED BY 'Atm@12345';
GRANT SELECT, INSERT, UPDATE ON atm_db.* TO 'atm_user'@'localhost';
FLUSH PRIVILEGES;

-- Quick check
SELECT card_number, holder_name, balance, status FROM accounts;