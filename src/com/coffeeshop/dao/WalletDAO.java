package com.coffeeshop.dao;

import com.coffeeshop.model.Wallet;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class WalletDAO {

    public Optional<Wallet> getWalletByUserId(int userId) {
        String sql = "SELECT wallet_id, user_id, balance FROM wallets WHERE user_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Wallet(
                        rs.getInt("wallet_id"),
                        rs.getInt("user_id"),
                        BigDecimal.valueOf(rs.getDouble("balance"))
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public boolean topUpWallet(int userId, BigDecimal amount) {
        String sql = """
            UPDATE wallets
            SET balance = balance + ?,
                last_updated = CURRENT_TIMESTAMP
            WHERE user_id = ?
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, amount.doubleValue());
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
