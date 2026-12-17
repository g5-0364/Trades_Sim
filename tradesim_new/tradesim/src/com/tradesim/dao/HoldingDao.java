package com.tradesim.dao;
import com.tradesim.db.DBConnection;
import java.sql.*;
import java.util.LinkedHashMap;

public class HoldingDao {
    public int getShares(int traderId, String symbol) throws SQLException {
        String sql = "SELECT quantity FROM holdings WHERE trader_id = ? AND symbol = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, traderId);
            ps.setString(2, symbol);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("quantity");
            }
        }
        return 0;
    }

    // qty is positive to add shares, negative to remove shares
    public void changeShares(int traderId, String symbol, int qty) throws SQLException {
        String update = "UPDATE holdings SET quantity = quantity + ? WHERE trader_id = ? AND symbol = ?";
        String insert = "INSERT INTO holdings (trader_id, symbol, quantity) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            // first try to change the existing row
            try (PreparedStatement ps = con.prepareStatement(update)) {
                ps.setInt(1, qty);
                ps.setInt(2, traderId);
                ps.setString(3, symbol);
                if (ps.executeUpdate() > 0) {
                    return;
                }
            }
            // no row yet, so create one
            try (PreparedStatement ps = con.prepareStatement(insert)) {
                ps.setInt(1, traderId);
                ps.setString(2, symbol);
                ps.setInt(3, qty);
                ps.executeUpdate();
            }
        }
    }

    // symbol -> quantity for one trader
    public LinkedHashMap<String, Integer> getAllShares(int traderId) throws SQLException {
        LinkedHashMap<String, Integer> shares = new LinkedHashMap<>();
        String sql = "SELECT symbol, quantity FROM holdings WHERE trader_id = ? AND quantity > 0 ORDER BY symbol";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, traderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                shares.put(rs.getString("symbol"), rs.getInt("quantity"));
            }
        }
        return shares;
    }
}
