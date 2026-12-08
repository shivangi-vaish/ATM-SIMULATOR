package com.atm.service;

import com.atm.dao.AccountDAO;
import com.atm.dao.TransactionDAO;
import com.atm.db.DBConnection;
import com.atm.model.Account;
import com.atm.model.Transaction;
import com.atm.model.TransactionType;
import com.atm.util.Money;
import com.atm.util.PinHasher;
import com.atm.util.Validator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Business logic of the ATM. The UI only talks to this class.
 *
 * Every operation that changes money runs inside a database transaction:
 *   1. setAutoCommit(false)
 *   2. lock the account row (SELECT ... FOR UPDATE)
 *   3. check the rules, update the balance, insert the transaction record
 *   4. commit()  - or rollback() if anything fails
 * So the balance and the transaction history can never get out of sync.
 */
public class ATMService {

    public static final int MAX_PIN_ATTEMPTS = 3;
    public static final int MINI_STATEMENT_SIZE = 10;
    public static final BigDecimal MAX_DEPOSIT_PER_TXN = new BigDecimal("50000");
    public static final BigDecimal MAX_WITHDRAWAL_PER_TXN = new BigDecimal("20000");
    public static final BigDecimal DAILY_WITHDRAWAL_LIMIT = new BigDecimal("40000");

    private static final String DB_ERROR = "Unable to reach the bank server. Please try again later.";

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    // ------------------------------------------------------------------ login

    /** Checks card + PIN. Three wrong PINs in a row block the card. */
    public Account login(String cardNumber, String pin) throws ATMException {
        Validator.requireCardNumber(cardNumber);
        Validator.requirePin(pin);

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Account acc = accountDAO.findByCardForUpdate(con, cardNumber);
                if (acc == null) {
                    throw new ATMException("Card not recognised.");
                }
                if (acc.isBlocked()) {
                    throw new ATMException("This card is blocked due to too many wrong PIN attempts. "
                            + "Please contact your bank.");
                }
                if (!PinHasher.matches(pin, acc.getPinHash())) {
                    int attempts = acc.getFailedAttempts() + 1;
                    boolean block = attempts >= MAX_PIN_ATTEMPTS;
                    accountDAO.updateLoginState(con, cardNumber, attempts, block);
                    con.commit(); // save the failed attempt even though login fails
                    if (block) {
                        throw new ATMException("Incorrect PIN. Your card has now been blocked.");
                    }
                    throw new ATMException("Incorrect PIN. " + (MAX_PIN_ATTEMPTS - attempts)
                            + " attempt(s) left before the card is blocked.");
                }
                if (acc.getFailedAttempts() > 0) {
                    accountDAO.updateLoginState(con, cardNumber, 0, false); // reset counter
                }
                con.commit();
                return acc;
            } catch (SQLException | ATMException e) {
                con.rollback(); // harmless if already committed
                throw e;
            }
        } catch (SQLException e) {
            throw new ATMException(DB_ERROR, e);
        }
    }

    // ------------------------------------------------------------------ balance

    public BigDecimal getBalance(String cardNumber) throws ATMException {
        return inTransaction(con -> requireActive(accountDAO.findByCard(con, cardNumber)).getBalance());
    }

    // ------------------------------------------------------------------ deposit

    /** @return the new balance */
    public BigDecimal deposit(String cardNumber, String amountText) throws ATMException {
        BigDecimal amount = Validator.parseAmount(amountText, MAX_DEPOSIT_PER_TXN);

        return inTransaction(con -> {
            Account acc = requireActive(accountDAO.findByCardForUpdate(con, cardNumber));
            BigDecimal newBalance = acc.getBalance().add(amount);
            accountDAO.updateBalance(con, cardNumber, newBalance);
            transactionDAO.insert(con, cardNumber, TransactionType.DEPOSIT, amount, newBalance);
            return newBalance;
        });
    }

    // ------------------------------------------------------------------ withdraw

    /** @return the new balance */
    public BigDecimal withdraw(String cardNumber, String amountText) throws ATMException {
        BigDecimal amount = Validator.parseAmount(amountText, MAX_WITHDRAWAL_PER_TXN);

        return inTransaction(con -> {
            Account acc = requireActive(accountDAO.findByCardForUpdate(con, cardNumber));

            if (acc.getBalance().compareTo(amount) < 0) {
                throw new ATMException("Insufficient balance. Available balance is "
                        + Money.format(acc.getBalance()) + ".");
            }

            BigDecimal withdrawnToday = transactionDAO.totalWithdrawnToday(con, cardNumber);
            if (withdrawnToday.add(amount).compareTo(DAILY_WITHDRAWAL_LIMIT) > 0) {
                BigDecimal remaining = DAILY_WITHDRAWAL_LIMIT.subtract(withdrawnToday).max(BigDecimal.ZERO);
                throw new ATMException("Daily withdrawal limit of " + Money.format(DAILY_WITHDRAWAL_LIMIT)
                        + " exceeded. You can withdraw up to " + Money.format(remaining) + " more today.");
            }

            BigDecimal newBalance = acc.getBalance().subtract(amount);
            accountDAO.updateBalance(con, cardNumber, newBalance);
            transactionDAO.insert(con, cardNumber, TransactionType.WITHDRAWAL, amount, newBalance);
            return newBalance;
        });
    }

    // ------------------------------------------------------------------ mini statement

    public List<Transaction> getMiniStatement(String cardNumber) throws ATMException {
        return inTransaction(con -> {
            requireActive(accountDAO.findByCard(con, cardNumber));
            return transactionDAO.findRecent(con, cardNumber, MINI_STATEMENT_SIZE);
        });
    }

    // ------------------------------------------------------------------ change PIN

    public void changePin(String cardNumber, String oldPin, String newPin, String confirmPin)
            throws ATMException {
        Validator.requirePin(oldPin);
        Validator.requireStrongPin(newPin);
        if (!newPin.equals(confirmPin)) {
            throw new ATMException("New PIN and Confirm PIN do not match.");
        }
        if (newPin.equals(oldPin)) {
            throw new ATMException("New PIN must be different from the current PIN.");
        }

        inTransaction(con -> {
            Account acc = requireActive(accountDAO.findByCardForUpdate(con, cardNumber));
            if (!PinHasher.matches(oldPin, acc.getPinHash())) {
                throw new ATMException("Current PIN is incorrect.");
            }
            accountDAO.updatePin(con, cardNumber, PinHasher.hash(newPin));
            transactionDAO.insert(con, cardNumber, TransactionType.PIN_CHANGE, BigDecimal.ZERO, acc.getBalance());
            return null;
        });
    }

    // ------------------------------------------------------------------ helpers

    private Account requireActive(Account acc) throws ATMException {
        if (acc == null) {
            throw new ATMException("Account not found.");
        }
        if (acc.isBlocked()) {
            throw new ATMException("This card is blocked. Please contact your bank.");
        }
        return acc;
    }

    /** A unit of work that runs on one connection. */
    @FunctionalInterface
    private interface TxWork<T> {
        T run(Connection con) throws SQLException, ATMException;
    }

    /** Runs the work in one DB transaction: commit on success, rollback on any error. */
    private <T> T inTransaction(TxWork<T> work) throws ATMException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                T result = work.run(con);
                con.commit();
                return result;
            } catch (SQLException | ATMException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new ATMException(DB_ERROR, e);
        }
    }
}
