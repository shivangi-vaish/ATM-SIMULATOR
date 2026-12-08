package com.atm.dao;

import com.atm.model.Account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * All SQL for the "accounts" table.
 * Every method receives a Connection from the service layer, so several DAO calls
 * can run inside ONE database transaction (commit together or roll back together).
 * PreparedStatement is used everywhere to prevent SQL injection.
 */
public class AccountDAO {

    private static final String SELECT_COLUMNS =
            "SELECT card_number, account_number, holder_name, pin_hash, balance, failed_attempts, status "
          + "FROM accounts WHERE card_number = ?";

    /** Plain read (used for balance enquiry). */
    public Account findByCard(Connection con, String cardNumber) throws SQLException {
        return find(con, SELECT_COLUMNS, cardNumber);
    }

    /**
     * Read AND lock the row until commit/rollback (SELECT ... FOR UPDATE).
     * This stops two simultaneous withdrawals from both seeing the old balance.
     */
    public Account findByCardForUpdate(Connection con, String cardNumber) throws SQLException {
        return find(con, SELECT_COLUMNS + " FOR UPDATE", cardNumber);
    }

    private Account find(Connection con, String sql, String cardNumber) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cardNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Account(
                        rs.getString("card_number"),
                        rs.getString("account_number"),
                        rs.getString("holder_name"),
                        rs.getString("pin_hash"),
                        rs.getBigDecimal("balance"),
                        rs.getInt("failed_attempts"),
                        rs.getString("status"));
            }
        }
    }

    public void updateBalance(Connection con, String cardNumber, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE card_number = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setString(2, cardNumber);
            ps.executeUpdate();
        }
    }

    /** Stores the wrong-PIN counter and blocks the card when the limit is reached. */
    public void updateLoginState(Connection con, String cardNumber, int failedAttempts, boolean block)
            throws SQLException {
        String sql = "UPDATE accounts SET failed_attempts = ?, status = ? WHERE card_number = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, failedAttempts);
            ps.setString(2, block ? "BLOCKED" : "ACTIVE");
            ps.setString(3, cardNumber);
            ps.executeUpdate();
        }
    }

    public void updatePin(Connection con, String cardNumber, String newPinHash) throws SQLException {
        String sql = "UPDATE accounts SET pin_hash = ? WHERE card_number = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPinHash);
            ps.setString(2, cardNumber);
            ps.executeUpdate();
        }
    }
}
