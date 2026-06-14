package xyz.lorcasdev.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import xyz.lorcasdev.model.Catalog;
import xyz.lorcasdev.model.CatalogItem;
import xyz.lorcasdev.model.Item;
import xyz.lorcasdev.model.enums.ComplexityLevel;
import xyz.lorcasdev.util.DatabaseConfig;

public class CatalogItemDAO {
    public List<CatalogItem> findAll() throws SQLException {
        List<CatalogItem> list = new ArrayList<>();
        String sql = """
            SELECT id, catalog_id, item_id, is_optional, is_active, complexity_level, price_override, hours_override
            FROM catalog_item
            ORDER BY id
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

    public CatalogItem findById(int id) throws SQLException {
        String sql = """
            SELECT id, catalog_id, item_id, is_optional, is_active, complexity_level, price_override, hours_override
            FROM catalog_item WHERE id = ?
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

    public int save(CatalogItem catalogItem) throws SQLException {
        String sql = """
            INSERT INTO catalog_item (catalog_id, item_id, is_optional, is_active, complexity_level, price_override, hours_override)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, catalogItem.getCatalog().getId());
            ps.setInt(2, catalogItem.getItem().getId());
            ps.setBoolean(3, catalogItem.isOptional());
            ps.setBoolean(4, catalogItem.isActive());
            ps.setObject(5, catalogItem.getComplexityLevel().toDb(), java.sql.Types.OTHER);
            if (catalogItem.getPriceOverride() != null) {
                ps.setInt(6, catalogItem.getPriceOverride());
            } else {
                ps.setNull(6, java.sql.Types.INTEGER);
            }
            if (catalogItem.getHoursOverride() != null) {
                ps.setDouble(7, catalogItem.getHoursOverride());
            } else {
                ps.setNull(7, java.sql.Types.DOUBLE);
            }
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("No se obtuvo el id generado para catalog_item");
    }

    public void update(CatalogItem catalogItem) throws SQLException {
        String sql = """
            UPDATE catalog_item
            SET catalog_id = ?, item_id = ?, is_optional = ?, is_active = ?,
                complexity_level = ?, price_override = ?, hours_override = ?
            WHERE id = ?
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, catalogItem.getCatalog().getId());
            ps.setInt(2, catalogItem.getItem().getId());
            ps.setBoolean(3, catalogItem.isOptional());
            ps.setBoolean(4, catalogItem.isActive());
            ps.setObject(5, catalogItem.getComplexityLevel().toDb(), java.sql.Types.OTHER);
            if (catalogItem.getPriceOverride() != null) {
                ps.setInt(6, catalogItem.getPriceOverride());
            } else {
                ps.setNull(6, java.sql.Types.INTEGER);
            }
            if (catalogItem.getHoursOverride() != null) {
                ps.setDouble(7, catalogItem.getHoursOverride());
            } else {
                ps.setNull(7, java.sql.Types.DOUBLE);
            }
            ps.setInt(8, catalogItem.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM catalog_item WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<CatalogItem> findByCatalogId(int catalogId) throws SQLException {
        List<CatalogItem> list = new ArrayList<>();
        String sql = """
            SELECT ci.id, ci.catalog_id, ci.item_id, ci.is_optional, ci.is_active,
                   ci.complexity_level, ci.price_override, ci.hours_override,
                   i.name AS item_name, i.base_unit_price, i.base_estimated_hours,
                   c.name AS catalog_name
            FROM catalog_item ci
            JOIN item i ON i.id = ci.item_id
            JOIN catalog c ON c.id = ci.catalog_id
            WHERE ci.catalog_id = ?
            ORDER BY ci.id
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, catalogId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowWithCatalogName(rs));
                }
            }
        }
        return list;
    }

    private CatalogItem mapRow(ResultSet rs) throws SQLException {
        Catalog catalog = new Catalog(rs.getInt("catalog_id"));
        Item item = new Item(rs.getInt("item_id"));

        java.math.BigDecimal priceOverrideRaw = (java.math.BigDecimal) rs.getObject("price_override");
        java.math.BigDecimal hoursOverrideRaw = (java.math.BigDecimal) rs.getObject("hours_override");

        return new CatalogItem(
            rs.getInt("id"),
            catalog,
            item,
            rs.getBoolean("is_optional"),
            rs.getBoolean("is_active"),
            ComplexityLevel.fromDb(rs.getString("complexity_level")),
            priceOverrideRaw != null ? priceOverrideRaw.intValue() : null,
            hoursOverrideRaw != null ? hoursOverrideRaw.doubleValue() : null
        );
    }

    private CatalogItem mapRowWithCatalogName(ResultSet rs) throws SQLException {
        Catalog catalog = new Catalog(rs.getInt("catalog_id"), rs.getString("catalog_name"));
        Item item = new Item(
            rs.getInt("item_id"),
            rs.getString("item_name"),
            null,
            rs.getInt("base_unit_price"),
            rs.getDouble("base_estimated_hours"),
            true
        );

        java.math.BigDecimal priceOverrideRaw = (java.math.BigDecimal) rs.getObject("price_override");
        java.math.BigDecimal hoursOverrideRaw = (java.math.BigDecimal) rs.getObject("hours_override");

        return new CatalogItem(
            rs.getInt("id"),
            catalog,
            item,
            rs.getBoolean("is_optional"),
            rs.getBoolean("is_active"),
            ComplexityLevel.fromDb(rs.getString("complexity_level")),
            priceOverrideRaw != null ? priceOverrideRaw.intValue() : null,
            hoursOverrideRaw != null ? hoursOverrideRaw.doubleValue() : null
        );
    }
}
