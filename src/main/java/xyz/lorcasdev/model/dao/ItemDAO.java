package xyz.lorcasdev.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import xyz.lorcasdev.model.Item;
import xyz.lorcasdev.util.DatabaseConfig;

public class ItemDAO {
    // ── Listar todos ──────────────────────────────────────────────────────
    public List<Item> findAll() throws SQLException {
        List<Item> list = new ArrayList<>();
        String sql = "SELECT id, name, description, base_unit_price, base_estimated_hours, is_active FROM item ORDER BY id";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Item(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("base_unit_price"),
                    rs.getDouble("base_estimated_hours"),
                    rs.getBoolean("is_active")
                ));
            }
        }
        return list;
    }

    // ── Buscar por ID ─────────────────────────────────────────────────────
    public Item findById(int id) throws SQLException {
        String sql = "SELECT id, name, description, base_unit_price, base_estimated_hours, is_active FROM item WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Item(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("base_unit_price"),
                        rs.getDouble("base_estimated_hours"),
                        rs.getBoolean("is_active")
                    );
                }
            }
        }
        return null;
    }

    // ── Items disponibles para un catálogo (no asociados aún) ───────────
    public List<Item> findAvailableByCatalogId(int catalogId) throws SQLException {
        List<Item> list = new ArrayList<>();
        String sql = """
            SELECT id, name, description, base_unit_price, base_estimated_hours, is_active
            FROM item
            WHERE id NOT IN (SELECT item_id FROM catalog_item WHERE catalog_id = ?)
            ORDER BY id
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, catalogId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Item(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("base_unit_price"),
                        rs.getDouble("base_estimated_hours"),
                        rs.getBoolean("is_active")
                    ));
                }
            }
        }
        return list;
    }

    // ── Guardar nuevo ─────────────────────────────────────────────────────
    public int save(Item item) throws SQLException {
        String sql = "INSERT INTO item (name, description, base_unit_price, base_estimated_hours, is_active) VALUES (?, ?, ?, ?, ?);";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, item.getName());
            ps.setString(2, item.getDescription());
            ps.setInt(3, item.getBaseUnitPrice());
            ps.setDouble(4, item.getBaseEstimatedHours());
            ps.setBoolean(5, item.isActive());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("No se obtuvo el id generado para item");
    }

    // ── Actualizar ────────────────────────────────────────────────────────
    public void update(Item item) throws SQLException {
        String sql = "UPDATE item SET name = ?, description = ?, base_unit_price = ?, base_estimated_hours = ?, is_active = ? WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getDescription());
            ps.setInt(3, item.getBaseUnitPrice());
            ps.setDouble(4, item.getBaseEstimatedHours());
            ps.setBoolean(5, item.isActive());
            ps.setInt(6, item.getId());
            ps.executeUpdate();
        }
    }

    // ── Eliminar ──────────────────────────────────────────────────────────
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM item WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
