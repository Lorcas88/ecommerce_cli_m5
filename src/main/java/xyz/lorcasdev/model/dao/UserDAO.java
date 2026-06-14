package xyz.lorcasdev.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import xyz.lorcasdev.model.User;
import xyz.lorcasdev.model.enums.Role;
import xyz.lorcasdev.util.DatabaseConfig;

public class UserDAO {

    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = """
            SELECT id, username, password_hash, email, full_name, role, is_active, created_at
            FROM app_user ORDER BY id
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public User findById(int id) throws SQLException {
        String sql = """
            SELECT id, username, password_hash, email, full_name, role, is_active, created_at
            FROM app_user WHERE id = ?
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public User findByUsername(String username) throws SQLException {
        String sql = """
            SELECT id, username, password_hash, email, full_name, role, is_active, created_at
            FROM app_user WHERE username = ?
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int save(User user) throws SQLException {
        String sql = """
            INSERT INTO app_user (username, password_hash, email, full_name, role, is_active)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getFullName());
            ps.setObject(5, user.getRole().toDb(), java.sql.Types.OTHER);
            ps.setBoolean(6, user.isActive());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("No se obtuvo el id generado para app_user");
    }

    public void update(User user) throws SQLException {
        String sql = """
            UPDATE app_user
            SET username = ?, email = ?, full_name = ?, role = ?, is_active = ?
            WHERE id = ?
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getFullName());
            ps.setObject(4, user.getRole().toDb(), java.sql.Types.OTHER);
            ps.setBoolean(5, user.isActive());
            ps.setInt(6, user.getId());
            ps.executeUpdate();
        }
    }

    public void updatePassword(int userId, String passwordHash) throws SQLException {
        String sql = "UPDATE app_user SET password_hash = ? WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM app_user WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("email"),
            rs.getString("full_name"),
            Role.fromDb(rs.getString("role")),
            rs.getBoolean("is_active"),
            rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
