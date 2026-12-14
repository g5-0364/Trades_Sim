package com.tradesim.dao;

import com.tradesim.db.DBConnection;
import com.tradesim.model.Order;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    // saves a new order and sets its id
    public void saveOrder(Order order) throws SQLException {
        String sql = "INSERT INTO orders (trader_id, symbol, side, type, price, quantity, remaining_qty, status) "
                   + "VALUES (?, ?, ?, 'LIMIT', ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getTraderId());
            ps.setString(2, order.getSymbol());
            ps.setString(3, order.getSide());
            ps.setDouble(4, order.getPrice());
            ps.setInt(5, order.getQuantity());
            ps.setInt(6, order.getRemainingQty());
            ps.setString(7, order.getStatus());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            order.setId(keys.getInt(1));
        }
    }

    // saves the new remaining quantity and status after a trade or cancel
    public void updateOrder(Order order) throws SQLException {
        String sql = "UPDATE orders SET remaining_qty = ?, status = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, order.getRemainingQty());
            ps.setString(2, order.getStatus());
            ps.setInt(3, order.getId());
            ps.executeUpdate();
        }
    }

    // orders still waiting (loaded when the program starts)
    public List<Order> getOpenOrders() throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE status = 'OPEN' OR status = 'PARTIAL' ORDER BY id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Order(rs.getInt("id"), rs.getInt("trader_id"), rs.getString("symbol"),
                        rs.getString("side"), rs.getDouble("price"), rs.getInt("quantity"),
                        rs.getInt("remaining_qty"), rs.getString("status")));
            }
        }
        return list;
    }
}
