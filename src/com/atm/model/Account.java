package com.atm.model;

import java.math.BigDecimal;

/** One customer account / ATM card (maps to the "accounts" table). */
public class Account {

    private String cardNumber;
    private String accountNumber;
    private String holderName;
    private String pinHash;
    private BigDecimal balance;
    private int failedAttempts;
    private String status;

    public Account(String cardNumber, String accountNumber, String holderName, String pinHash,
                   BigDecimal balance, int failedAttempts, String status) {
        this.cardNumber = cardNumber;
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.pinHash = pinHash;
        this.balance = balance;
        this.failedAttempts = failedAttempts;
        this.status = status;
    }

    public boolean isBlocked() {
        return "BLOCKED".equals(status);
    }

    /** e.g. "XXXX XXXX XXXX 9010" - never show the full card number on screen. */
    public String getMaskedCardNumber() {
        return "XXXX XXXX XXXX " + cardNumber.substring(cardNumber.length() - 4);
    }

    public String getCardNumber()     { return cardNumber; }
    public String getAccountNumber()  { return accountNumber; }
    public String getHolderName()     { return holderName; }
    public String getPinHash()        { return pinHash; }
    public BigDecimal getBalance()    { return balance; }
    public int getFailedAttempts()    { return failedAttempts; }
    public String getStatus()         { return status; }
}
