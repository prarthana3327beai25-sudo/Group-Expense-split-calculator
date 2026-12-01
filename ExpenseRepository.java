package com.groupsplit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExpenseRepository {

    public void addMember(String name) throws SQLException {
        String sql = "INSERT INTO members(name) VALUES (?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
        }
    }

    public List<Member> getMembers() throws SQLException {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT id, name FROM members ORDER BY name";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                members.add(new Member(rs.getInt("id"), rs.getString("name")));
            }
        }
        return members;
    }

    public void addExpense(String description, double amount, int paidById)
            throws SQLException {
        String sql = "INSERT INTO expenses(description, amount, paid_by_member_id) VALUES (?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, description);
            ps.setBigDecimal(2, java.math.BigDecimal.valueOf(amount));
            ps.setInt(3, paidById);
            ps.executeUpdate();
        }
    }

    public List<Expense> getExpenses() throws SQLException {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT id, description, amount, paid_by_member_id, created_at " +
                     "FROM expenses ORDER BY created_at DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                expenses.add(new Expense(
                    rs.getInt("id"),
                    rs.getString("description"),
                    rs.getBigDecimal("amount"),
                    rs.getInt("paid_by_member_id"),
                    rs.getTimestamp("created_at").toLocalDateTime()
                ));
            }
        }
        return expenses;
    }
}
