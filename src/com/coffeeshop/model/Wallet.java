package com.coffeeshop.model;

import java.math.BigDecimal;

public class Wallet {
    private int id;
    private int userId;
    private BigDecimal balance;

    public Wallet(int id, int userId, BigDecimal balance) {
        this.id = id;
        this.userId = userId;
        this.balance = balance;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public BigDecimal getBalance() { return balance; }

    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
