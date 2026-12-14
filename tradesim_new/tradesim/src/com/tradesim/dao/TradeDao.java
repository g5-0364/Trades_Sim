package com.tradesim.dao;

import com.tradesim.db.DBConnection;
import com.tradesim.model.Trade;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TradeDao {

    public void saveTrade(Trade trade) throws SQLException {
        String sql = "INSERT INTO trades (buy_order_id, sell_order_id, symbol, price, quantity) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, trade.getBuyOrderId());
            ps.setInt(2, trade.getSellOrderId());
            ps.setString(3, trade.getSymbol());
            ps.setDouble(4, trade.getPrice());
            ps.setInt(5, trade.getQuantity());
            ps.executeUpdate();
        }
    }

    public List<Trade> getAllTrades() throws SQLException {
        List<Trade> list = new ArrayList<>();
        // join with orders twice to find who was the buyer and who was the seller
        String sql = "SELECT t.*, b.trader_id AS buyer_id, s.trader_id AS seller_id "
                   + "FROM trades t "
                   + "JOIN orders b ON t.buy_order_id = b.id "
                   + "JOIN orders s ON t.sell_order_id = s.id "
                   + "ORDER BY t.id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Trade(rs.getInt("buy_order_id"), rs.getInt("sell_order_id"),
                        rs.getInt("buyer_id"), rs.getInt("seller_id"),
                        rs.getString("symbol"), rs.getDouble("price"), rs.getInt("quantity")));
            }
        }
        return list;
    }
}
