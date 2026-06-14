package xyz.lorcasdev.model.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import xyz.lorcasdev.model.Catalog;
import xyz.lorcasdev.util.DatabaseConfig;

public class CatalogDAO {
    // ── Helper: map row to Catalog ──────────────────────────────────────────
    private Catalog mapRow(ResultSet rs) throws SQLException {
        BigDecimal priceBD = (BigDecimal) rs.getObject("price");
        BigDecimal hoursBD = (BigDecimal) rs.getObject("estimated_base_hours");

        return new Catalog(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description"),
            priceBD != null ? priceBD.intValue() : 0,
            rs.getBoolean("is_active"),
            hoursBD != null ? hoursBD.doubleValue() : 0.0,
            rs.getString("image_url")
        );
    }

    // ── List all the catalogs ─────────────────────────────────────────────
    public List<Catalog> findAll() throws SQLException {
        List<Catalog> list = new ArrayList<>();
        String sql = "SELECT id, name, description, price, is_active, estimated_base_hours, image_url FROM catalog ORDER BY id";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
        		PreparedStatement ps = con.prepareStatement(sql);
        				ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── Find a catalog by id ──────────────────────────────────────────────
    public Catalog findById(int id) throws SQLException {
        String sql = "SELECT id, name, description, price, is_active, estimated_base_hours, image_url FROM catalog WHERE id = ?";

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

    // ── Add catalog ───────────────────────────────────────────────────────
    public int save(Catalog catalog) throws SQLException {
        String sql = "INSERT INTO catalog (name, description, image_url) VALUES (?, ?, ?);";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, catalog.getName());
            ps.setString(2, catalog.getDescription());
            ps.setString(3, catalog.getImageUrl());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("No se obtuvo el id generado para catalog");
    }

    // ── Update catalog ────────────────────────────────────────────────────
    public void update(Catalog catalog) throws SQLException {
    	String sql = "UPDATE catalog SET name = ?, description = ?, image_url = ? WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
        		PreparedStatement ps = con.prepareStatement(sql)) {
        	ps.setString(1, catalog.getName());
            ps.setString(2, catalog.getDescription());
            ps.setString(3, catalog.getImageUrl());
            ps.setInt(4, catalog.getId());
            ps.executeUpdate();
        }
    }

    // ── Delete catalog ──────────────────────────────────────────────────────
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM catalog WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
        		PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ── Recalculate price and estimated_base_hours from catalog items ──────
    public void recalculateTotals(int catalogId) throws SQLException {
        String sql = """
            UPDATE catalog SET
                price = COALESCE((
                    SELECT SUM(COALESCE(ci.price_override, i.base_unit_price))
                    FROM catalog_item ci
                    JOIN item i ON i.id = ci.item_id
                    WHERE ci.catalog_id = ? AND ci.is_active = TRUE
                ), 0),
                estimated_base_hours = COALESCE((
                    SELECT SUM(COALESCE(ci.hours_override, i.base_estimated_hours))
                    FROM catalog_item ci
                    JOIN item i ON i.id = ci.item_id
                    WHERE ci.catalog_id = ? AND ci.is_active = TRUE
                ), 0)
            WHERE id = ?
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, catalogId);
            ps.setInt(2, catalogId);
            ps.setInt(3, catalogId);
            ps.executeUpdate();
        }
    }
}
