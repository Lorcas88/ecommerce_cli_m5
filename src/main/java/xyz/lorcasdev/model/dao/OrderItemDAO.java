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
import xyz.lorcasdev.model.Order;
import xyz.lorcasdev.model.OrderItem;
import xyz.lorcasdev.util.DatabaseConfig;

public class OrderItemDAO {
    public List<OrderItem> findAll() throws SQLException {
        List<OrderItem> list = new ArrayList<>();
        String sql = """
            SELECT id, order_id, catalog_item_id, quantity, unit_price, line_total, estimated_hours
            FROM order_item ORDER BY id
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new OrderItem(
                    rs.getInt("id"),
                    new Order(rs.getInt("order_id")),
                    new CatalogItem(rs.getInt("catalog_item_id")),
                    rs.getInt("quantity"),
                    rs.getInt("unit_price"),
                    rs.getInt("line_total"),
                    rs.getDouble("estimated_hours")
                ));
            }
        }
        return list;
    }

    public List<OrderItem> findEnrichedByOrderId(int orderId) throws SQLException {
        String sql = """
            SELECT oi.id, oi.order_id, oi.catalog_item_id, oi.quantity, oi.unit_price, oi.line_total, oi.estimated_hours,
                   ci.is_optional, ci.is_active, ci.price_override, ci.hours_override, ci.complexity_level,
                   i.id AS item_id, i.name AS item_name,
                   c.id AS catalog_id, c.name AS catalog_name
            FROM order_item oi
            JOIN catalog_item ci ON oi.catalog_item_id = ci.id
            JOIN item i ON ci.item_id = i.id
            JOIN catalog c ON ci.catalog_id = c.id
            WHERE oi.order_id = ?
            ORDER BY oi.id
        """;
        List<OrderItem> list = new ArrayList<>();
        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Item item = new Item(rs.getInt("item_id"));
                    item.setName(rs.getString("item_name"));

                    Catalog catalog = new Catalog(rs.getInt("catalog_id"));
                    catalog.setName(rs.getString("catalog_name"));

                    CatalogItem ci = new CatalogItem(rs.getInt("catalog_item_id"));
                    ci.setIsOptional(rs.getBoolean("is_optional"));
                    ci.setActive(rs.getBoolean("is_active"));
                    ci.setPriceOverride(rs.getObject("price_override") != null ? rs.getInt("price_override") : null);
                    ci.setHoursOverride(rs.getObject("hours_override") != null ? rs.getDouble("hours_override") : null);
                    String cl = rs.getString("complexity_level");
                    if (cl != null) {
                        try { ci.setComplexityLevel(xyz.lorcasdev.model.enums.ComplexityLevel.valueOf(cl.toUpperCase())); } catch (Exception ignored) {}
                    }
                    ci.setItem(item);
                    ci.setCatalog(catalog);

                    list.add(new OrderItem(
                        rs.getInt("id"),
                        new Order(rs.getInt("order_id")),
                        ci,
                        rs.getInt("quantity"),
                        rs.getInt("unit_price"),
                        rs.getInt("line_total"),
                        rs.getDouble("estimated_hours")
                    ));
                }
            }
        }
        return list;
    }

    public OrderItem findById(int id) throws SQLException {
        String sql = "SELECT id, order_id, catalog_item_id, quantity, unit_price, line_total, estimated_hours FROM order_item WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new OrderItem(
                        rs.getInt("id"),
                        new Order(rs.getInt("order_id")),
                        new CatalogItem(rs.getInt("catalog_item_id")),
                        rs.getInt("quantity"),
                        rs.getInt("unit_price"),
                        rs.getInt("line_total"),
                        rs.getDouble("estimated_hours")
                    );
                }
            }
        }
        return null;
    }

    public int save(OrderItem orderItem) throws SQLException {
        try (Connection con = DatabaseConfig.getInstance().getConexion()) {
            return save(con, orderItem);
        }
    }

    public int save(Connection con, OrderItem orderItem) throws SQLException {
        String sql = "INSERT INTO order_item (order_id, catalog_item_id, quantity, unit_price, line_total, estimated_hours) VALUES (?, ?, ?, ?, ?, ?) RETURNING id";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderItem.getOrder().getId());
            ps.setInt(2, orderItem.getCatalogItem().getId());
            ps.setInt(3, orderItem.getQuantity());
            ps.setInt(4, orderItem.getUnitPrice());
            ps.setInt(5, orderItem.getLineTotal());
            ps.setDouble(6, orderItem.getEstimatedHours());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("No se obtuvo el id generado para order_item");
    }

    public void update(OrderItem orderItem) throws SQLException {
        String sql = "UPDATE order_item SET order_id = ?, catalog_item_id = ?, quantity = ?, unit_price = ?, line_total = ?, estimated_hours = ? WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderItem.getOrder().getId());
            ps.setInt(2, orderItem.getCatalogItem().getId());
            ps.setInt(3, orderItem.getQuantity());
            ps.setInt(4, orderItem.getUnitPrice());
            ps.setInt(5, orderItem.getLineTotal());
            ps.setDouble(6, orderItem.getEstimatedHours());
            ps.setInt(7, orderItem.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM order_item WHERE id = ?";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }


}
