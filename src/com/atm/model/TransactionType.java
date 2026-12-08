package com.atm.model;

/** Must match the ENUM values of transactions.txn_type in MySQL. */
public enum TransactionType {
    DEPOSIT,
    WITHDRAWAL,
    PIN_CHANGE
}
