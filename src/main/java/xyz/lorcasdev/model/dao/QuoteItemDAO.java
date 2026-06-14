package xyz.lorcasdev.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import xyz.lorcasdev.model.CatalogItem;
import xyz.lorcasdev.model.Quote;
import xyz.lorcasdev.model.QuoteItem;
import xyz.lorcasdev.util.DatabaseConfig;

public class QuoteItemDAO {
    public List<QuoteItem> findAll() throws SQLException {
        List<QuoteItem> list = new ArrayList<>();
        String sql = """
            SELECT id, quote_id, catalog_item_id, quantity, unit_price, estimated_hours, line_total
            FROM quote_item ORDER BY id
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

    public QuoteItem findById(int id) throws SQLException {
        String sql = """
            SELECT id, quote_id, catalog_item_id, quantity, unit_price, estimated_hours, line_total
            FROM quote_item WHERE id = ?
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

    public List<QuoteItem> findByQuoteId(int quoteId) throws SQLException {
        List<QuoteItem> list = new ArrayList<>();
        String sql = """
            SELECT qi.id, qi.quote_id, qi.catalog_item_id, qi.quantity, qi.unit_price, qi.estimated_hours, qi.line_total,
                   ci.is_optional, ci.is_active, ci.complexity_level, ci.price_override, ci.hours_override,
                   c.id AS catalog_id, c.name AS catalog_name,
                   i.id AS item_id, i.name AS item_name, i.base_unit_price, i.base_estimated_hours
            FROM quote_item qi
            JOIN catalog_item ci ON ci.id = qi.catalog_item_id
            JOIN item i ON i.id = ci.item_id
            JOIN catalog c ON c.id = ci.catalog_id
            WHERE qi.quote_id = ? ORDER BY c.name, qi.id
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quoteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowWithDetails(rs));
                }
            }
        }
        return list;
    }

    public int save(QuoteItem quoteItem) throws SQLException {
        String sql = "INSERT INTO quote_item (quote_id, catalog_item_id, quantity, unit_price, estimated_hours, line_total) VALUES (?, ?, ?, ?, ?, ?);";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, quoteItem.getQuote().getId());
            ps.setInt(2, quoteItem.getCatalogItem().getId());
            ps.setInt(3, quoteItem.getQuantity());
            ps.setInt(4, quoteItem.getUnitPrice());
            ps.setDouble(5, quoteItem.getEstimatedHours());
            ps.setInt(6, quoteItem.getLineTotal());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("No se obtuvo el id generado para quote_item");
    }

    public int save(QuoteItem quoteItem, int quoteId) throws SQLException {
        try (Connection con = DatabaseConfig.getInstance().getConexion()) {
            return save(con, quoteItem, quoteId);
        }
    }

    public int save(Connection con, QuoteItem quoteItem, int quoteId) throws SQLException {
        String sql = "INSERT INTO quote_item (quote_id, catalog_item_id, quantity, unit_price, estimated_hours, line_total) VALUES (?, ?, ?, ?, ?, ?) RETURNING id";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quoteId);
            ps.setInt(2, quoteItem.getCatalogItem().getId());
            ps.setInt(3, quoteItem.getQuantity());
            ps.setInt(4, quoteItem.getUnitPrice());
            ps.setDouble(5, quoteItem.getEstimatedHours());
            ps.setInt(6, quoteItem.getLineTotal());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("No se obtuvo el id generado para quote_item");
    }

    public void update(QuoteItem quoteItem) throws SQLException {
        String sql = "UPDATE quote_item SET quote_id = ?, catalog_item_id = ?, quantity = ?, unit_price = ?, estimated_hours = ?, line_total = ? WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quoteItem.getQuote().getId());
            ps.setInt(2, quoteItem.getCatalogItem().getId());
            ps.setInt(3, quoteItem.getQuantity());
            ps.setInt(4, quoteItem.getUnitPrice());
            ps.setDouble(5, quoteItem.getEstimatedHours());
            ps.setInt(6, quoteItem.getLineTotal());
            ps.setInt(7, quoteItem.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM quote_item WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void deleteByQuoteId(int quoteId) throws SQLException {
        String sql = "DELETE FROM quote_item WHERE quote_id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quoteId);
            ps.executeUpdate();
        }
    }

    public void deleteByQuoteAndCatalog(int quoteId, int catalogId) throws SQLException {
        String sql = """
            DELETE FROM quote_item WHERE quote_id = ? AND catalog_item_id IN (
                SELECT id FROM catalog_item WHERE catalog_id = ?
            )
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quoteId);
            ps.setInt(2, catalogId);
            ps.executeUpdate();
        }
    }

    private QuoteItem mapRow(ResultSet rs) throws SQLException {
        return new QuoteItem(
            rs.getInt("id"),
            new Quote(rs.getInt("quote_id")),
            new CatalogItem(rs.getInt("catalog_item_id")),
            rs.getInt("quantity"),
            rs.getInt("unit_price"),
            rs.getDouble("estimated_hours"),
            rs.getInt("line_total")
        );
    }

    private QuoteItem mapRowWithDetails(ResultSet rs) throws SQLException {
        xyz.lorcasdev.model.Catalog catalog = new xyz.lorcasdev.model.Catalog(
            rs.getInt("catalog_id") != 0 ? rs.getInt("catalog_id") : 0,
            rs.getString("catalog_name")
        );

        xyz.lorcasdev.model.Item item = new xyz.lorcasdev.model.Item(
            rs.getInt("item_id") != 0 ? rs.getInt("item_id") : 0,
            rs.getString("item_name"),
            null,
            rs.getInt("base_unit_price"),
            rs.getDouble("base_estimated_hours"),
            true
        );

        java.math.BigDecimal priceOverrideRaw = (java.math.BigDecimal) rs.getObject("price_override");
        java.math.BigDecimal hoursOverrideRaw = (java.math.BigDecimal) rs.getObject("hours_override");

        CatalogItem ci = new CatalogItem(
            rs.getInt("catalog_item_id"),
            catalog,
            item,
            rs.getBoolean("is_optional"),
            rs.getBoolean("is_active"),
            xyz.lorcasdev.model.enums.ComplexityLevel.fromDb(rs.getString("complexity_level")),
            priceOverrideRaw != null ? priceOverrideRaw.intValue() : null,
            hoursOverrideRaw != null ? hoursOverrideRaw.doubleValue() : null
        );

        return new QuoteItem(
            rs.getInt("id"),
            new Quote(rs.getInt("quote_id")),
            ci,
            rs.getInt("quantity"),
            rs.getInt("unit_price"),
            rs.getDouble("estimated_hours"),
            rs.getInt("line_total")
        );
    }
}
