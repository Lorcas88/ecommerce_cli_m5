package xyz.lorcasdev.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import xyz.lorcasdev.model.Customer;
import xyz.lorcasdev.util.DatabaseConfig;

public class CustomerDAO {
    public List<Customer> findAll() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT id, user_id, company_name, phone, address, created_at FROM customer ORDER BY id";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Customer findById(int id) throws SQLException {
        String sql = "SELECT id, user_id, company_name, phone, address, created_at FROM customer WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public Customer findByUserId(int userId) throws SQLException {
        String sql = "SELECT id, user_id, company_name, phone, address, created_at FROM customer WHERE user_id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public int countByUserId(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM customer WHERE user_id = ?";
        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("company_name"),
            rs.getString("phone"),
            rs.getString("address"),
            rs.getTimestamp("created_at").toLocalDateTime()
        );
    }

    public int save(Customer customer) throws SQLException {
        String sql = "INSERT INTO customer (user_id, company_name, phone, address) VALUES (?, ?, ?, ?);";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, customer.getUserId());
            ps.setString(2, customer.getCompanyName());
            ps.setString(3, customer.getPhone());
            ps.setString(4, customer.getAddress());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("No se obtuvo el id generado para customer");
    }

    public void update(Customer customer) throws SQLException {
        String sql = "UPDATE customer SET company_name = ?, phone = ?, address = ? WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, customer.getCompanyName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getAddress());
            ps.setInt(4, customer.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM customer WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Map<Integer, Customer> findByIds(List<Integer> ids) throws SQLException {
        Map<Integer, Customer> map = new HashMap<>();
        if (ids.isEmpty()) return map;

        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            placeholders.append(i > 0 ? "," : "").append("?");
        }

        String sql = "SELECT id, user_id, company_name, phone, address, created_at FROM customer WHERE id IN (" + placeholders + ")";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < ids.size(); i++) {
                ps.setInt(i + 1, ids.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Customer c = mapRow(rs);
                    map.put(c.getId(), c);
                }
            }
        }
        return map;
    }
}
