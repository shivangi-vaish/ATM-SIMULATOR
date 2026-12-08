package com.atm.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One row of the "transactions" table. */
public class Transaction {

    private final int id;
    private final TransactionType type;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private final LocalDateTime time;

    public Transaction(int id, TransactionType type, BigDecimal amount,
                       BigDecimal balanceAfter, LocalDateTime time) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.time = time;
    }

    public int getId()                  { return id; }
    public TransactionType getType()    { return type; }
    public BigDecimal getAmount()       { return amount; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public LocalDateTime getTime()      { return time; }
}
