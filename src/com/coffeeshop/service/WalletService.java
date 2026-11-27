package com.coffeeshop.service;

import com.coffeeshop.dao.WalletDAO;
import com.coffeeshop.model.Wallet;

import java.math.BigDecimal;
import java.util.Optional;

public class WalletService {
    private final WalletDAO walletDAO = new WalletDAO();

    public Optional<Wallet> getWallet(int userId) {
        return walletDAO.getWalletByUserId(userId);
    }

    public boolean topUp(int userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return walletDAO.topUpWallet(userId, amount);
    }
}
