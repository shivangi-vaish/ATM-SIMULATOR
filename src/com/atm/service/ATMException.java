package com.atm.service;

/**
 * A business-rule error whose message is safe to show to the ATM user,
 * e.g. "Insufficient balance" or "Incorrect PIN".
 */
public class ATMException extends Exception {

    private static final long serialVersionUID = 1L;

    public ATMException(String message) {
        super(message);
    }

    public ATMException(String message, Throwable cause) {
        super(message, cause);
    }
}
