package com.tradesim.dao;

import com.tradesim.db.DBConnection;
import com.tradesim.model.Trader;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TraderDao {

    // inserts a trader and returns the id MySQL gave it
    public int addTrader(String name, double cash) throws SQLException {
        String sql = "INSERT INTO traders (name, cash_balance) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setDouble(2, cash);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            return keys.getInt(1);
        }
    }

    public List<Trader> getAllTraders() throws SQLException {
        List<Trader> list = new ArrayList<>();
        String sql = "SELECT * FROM traders ORDER BY id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Trader(rs.getInt("id"), rs.getString("name"), rs.getDouble("cash_balance")));
            }
        }
        return list;
    }

    // returns null if no trader has this id
    public Trader getTrader(int id) throws SQLException {
        String sql = "SELECT * FROM traders WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Trader(rs.getInt("id"), rs.getString("name"), rs.getDouble("cash_balance"));
            }
        }
        return null;
    }

    // amount is positive to add cash, negative to remove cash
    public void changeCash(int id, double amount) throws SQLException {
        String sql = "UPDATE traders SET cash_balance = cash_balance + ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
}
