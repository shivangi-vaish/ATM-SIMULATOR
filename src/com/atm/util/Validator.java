package com.atm.util;

import com.atm.service.ATMException;

import java.math.BigDecimal;

/** Input validation rules. Each method throws ATMException with a user-friendly message. */
public final class Validator {

    /** The ATM only dispenses / accepts notes in multiples of this amount. */
    public static final BigDecimal NOTE_DENOMINATION = new BigDecimal("100");

    private Validator() {
    }

    public static void requireCardNumber(String card) throws ATMException {
        if (card == null || !card.matches("\\d{16}")) {
            throw new ATMException("Card number must be exactly 16 digits.");
        }
    }

    public static void requirePin(String pin) throws ATMException {
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new ATMException("PIN must be exactly 4 digits.");
        }
    }

    /** A new PIN must be 4 digits and not something easy like 0000 or 1111. */
    public static void requireStrongPin(String pin) throws ATMException {
        requirePin(pin);
        if (pin.chars().distinct().count() == 1) {
            throw new ATMException("PIN cannot use the same digit four times (e.g. 1111).");
        }
        if ("1234".equals(pin) || "4321".equals(pin)) {
            throw new ATMException("PIN is too easy to guess. Choose another.");
        }
    }

    /**
     * Converts the text typed by the user into a valid amount.
     * Rules: not empty, numeric, whole rupees, greater than zero,
     * a multiple of 100, and not above the per-transaction maximum.
     */
    public static BigDecimal parseAmount(String text, BigDecimal maxPerTransaction) throws ATMException {
        if (text == null || text.trim().isEmpty()) {
            throw new ATMException("Please enter an amount.");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            throw new ATMException("Amount must be a number.");
        }
        if (amount.signum() <= 0) {
            throw new ATMException("Amount must be greater than zero.");
        }
        if (amount.stripTrailingZeros().scale() > 0) {
            throw new ATMException("Amount must be in whole rupees (no paise).");
        }
        if (amount.remainder(NOTE_DENOMINATION).signum() != 0) {
            throw new ATMException("Amount must be a multiple of Rs. 100.");
        }
        if (amount.compareTo(maxPerTransaction) > 0) {
            throw new ATMException("Maximum per transaction is " + Money.format(maxPerTransaction) + ".");
        }
        return amount.setScale(2);
    }
}
