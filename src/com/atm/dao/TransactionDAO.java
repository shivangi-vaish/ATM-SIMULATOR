package com.atm.dao;

import com.atm.model.Transaction;
import com.atm.model.TransactionType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the "transactions" table. */
public class TransactionDAO {

    public void insert(Connection con, String cardNumber, TransactionType type,
                       BigDecimal amount, BigDecimal balanceAfter) throws SQLException {
        String sql = "INSERT INTO transactions (card_number, txn_type, amount, balance_after) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cardNumber);
            ps.setString(2, type.name());
            ps.setBigDecimal(3, amount);
            ps.setBigDecimal(4, balanceAfter);
            ps.executeUpdate();
        }
    }

    /** Latest money transactions (deposits and withdrawals), newest first. */
    public List<Transaction> findRecent(Connection con, String cardNumber, int limit) throws SQLException {
        String sql = "SELECT txn_id, txn_type, amount, balance_after, txn_time FROM transactions "
                   + "WHERE card_number = ? AND txn_type IN ('DEPOSIT','WITHDRAWAL') "
                   + "ORDER BY txn_time DESC, txn_id DESC LIMIT ?";
        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cardNumber);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                            rs.getInt("txn_id"),
                            TransactionType.valueOf(rs.getString("txn_type")),
                            rs.getBigDecimal("amount"),
                            rs.getBigDecimal("balance_after"),
                            rs.getTimestamp("txn_time").toLocalDateTime()));
                }
            }
        }
        return list;
    }

    /** Sum of today's withdrawals - used to enforce the daily withdrawal limit. */
    public BigDecimal totalWithdrawnToday(Connection con, String cardNumber) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions "
                   + "WHERE card_number = ? AND txn_type = 'WITHDRAWAL' AND txn_time >= CURDATE()";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cardNumber);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }
}
