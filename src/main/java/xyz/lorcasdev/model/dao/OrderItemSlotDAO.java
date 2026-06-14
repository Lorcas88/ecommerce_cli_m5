package xyz.lorcasdev.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import xyz.lorcasdev.model.Catalog;
import xyz.lorcasdev.model.CatalogItem;
import xyz.lorcasdev.model.Item;
import xyz.lorcasdev.model.OrderItem;
import xyz.lorcasdev.model.OrderItemSlot;
import xyz.lorcasdev.util.DatabaseConfig;

public class OrderItemSlotDAO {

    private OrderItemSlot mapRow(ResultSet rs) throws SQLException {
        OrderItemSlot ois = new OrderItemSlot();
        ois.setId(rs.getInt("id"));

        OrderItem oi = new OrderItem(rs.getInt("order_item_id"));
        ois.setOrderItem(oi);

        java.sql.Date d = rs.getDate("slot_date");
        if (d != null) ois.setSlotDate(d.toLocalDate());

        ois.setAssignedHours(rs.getDouble("assigned_hours"));
        ois.setCompletedHours(rs.getDouble("completed_hours"));

        java.sql.Timestamp ts = rs.getTimestamp("completed_at");
        if (ts != null) ois.setCompletedAt(ts.toLocalDateTime());

        int cb = rs.getInt("completed_by");
        if (!rs.wasNull()) ois.setCompletedBy(cb);

        return ois;
    }

    private OrderItemSlot mapRowEnriched(ResultSet rs) throws SQLException {
        OrderItemSlot ois = mapRow(rs);

        OrderItem oi = ois.getOrderItem();
        oi.setQuantity(rs.getInt("oi_quantity"));
        oi.setUnitPrice(rs.getInt("oi_unit_price"));
        oi.setLineTotal(rs.getInt("oi_line_total"));
        oi.setEstimatedHours(rs.getDouble("oi_estimated_hours"));

        CatalogItem ci = new CatalogItem(rs.getInt("ci_id"));
        ci.setIsOptional(rs.getBoolean("ci_is_optional"));
        ci.setActive(rs.getBoolean("ci_is_active"));
        ci.setPriceOverride(rs.getObject("ci_price_override") != null ? rs.getInt("ci_price_override") : null);
        ci.setHoursOverride(rs.getObject("ci_hours_override") != null ? rs.getDouble("ci_hours_override") : null);

        String cl = rs.getString("ci_complexity_level");
        if (cl != null) {
            try { ci.setComplexityLevel(xyz.lorcasdev.model.enums.ComplexityLevel.valueOf(cl.toUpperCase())); } catch (Exception ignored) {}
        }

        Item item = new Item(rs.getInt("item_id"));
        item.setName(rs.getString("item_name"));
        ci.setItem(item);

        Catalog catalog = new Catalog(rs.getInt("catalog_id"));
        catalog.setName(rs.getString("catalog_name"));
        ci.setCatalog(catalog);

        oi.setCatalogItem(ci);

        return ois;
    }

    public OrderItemSlot findById(int id) throws SQLException {
        String sql = "SELECT * FROM order_item_slot WHERE id = ?";
        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<OrderItemSlot> findByOrderId(int orderId) throws SQLException {
        String sql = """
            SELECT ois.*
            FROM order_item_slot ois
            JOIN order_item oi ON ois.order_item_id = oi.id
            WHERE oi.order_id = ?
            ORDER BY ois.slot_date
        """;
        List<OrderItemSlot> list = new ArrayList<>();
        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<OrderItemSlot> findEnrichedByOrderId(int orderId) throws SQLException {
        String sql = """
            SELECT ois.*,
                   oi.quantity AS oi_quantity, oi.unit_price AS oi_unit_price,
                   oi.line_total AS oi_line_total, oi.estimated_hours AS oi_estimated_hours,
                   ci.id AS ci_id, ci.is_optional AS ci_is_optional, ci.is_active AS ci_is_active,
                   ci.price_override AS ci_price_override, ci.hours_override AS ci_hours_override,
                   ci.complexity_level AS ci_complexity_level,
                   i.id AS item_id, i.name AS item_name,
                   c.id AS catalog_id, c.name AS catalog_name
            FROM order_item_slot ois
            JOIN order_item oi ON ois.order_item_id = oi.id
            JOIN catalog_item ci ON oi.catalog_item_id = ci.id
            JOIN item i ON ci.item_id = i.id
            JOIN catalog c ON ci.catalog_id = c.id
            WHERE oi.order_id = ?
            ORDER BY ois.slot_date
        """;
        List<OrderItemSlot> list = new ArrayList<>();
        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRowEnriched(rs));
            }
        }
        return list;
    }

    public boolean allSlotsCompleted(int orderId) throws SQLException {
        String sql = """
            SELECT COUNT(*) AS total, SUM(CASE WHEN ois.completed_hours >= ois.assigned_hours THEN 1 ELSE 0 END) AS completed
            FROM order_item_slot ois
            JOIN order_item oi ON ois.order_item_id = oi.id
            WHERE oi.order_id = ?
        """;
        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int completed = rs.getInt("completed");
                    return total > 0 && total == completed;
                }
            }
        }
        return false;
    }

    public void updateProgress(int id, double completedHours, int userId) throws SQLException {
        String sql = "UPDATE order_item_slot SET completed_hours = ?, completed_at = CURRENT_TIMESTAMP, completed_by = ? WHERE id = ?";
        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, completedHours);
            ps.setInt(2, userId);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void save(OrderItemSlot slot) throws SQLException {
        String sql = "INSERT INTO order_item_slot (order_item_id, slot_date, assigned_hours, completed_hours) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, slot.getOrderItem().getId());
            ps.setDate(2, java.sql.Date.valueOf(slot.getSlotDate()));
            ps.setDouble(3, slot.getAssignedHours());
            ps.setDouble(4, slot.getCompletedHours());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) slot.setId(rs.getInt(1));
            }
        }
    }

    public void deleteByOrderId(int orderId) throws SQLException {
        try (Connection con = DatabaseConfig.getInstance().getConexion()) {
            deleteByOrderId(con, orderId);
        }
    }

    public void deleteByOrderId(Connection con, int orderId) throws SQLException {
        String sql = "DELETE FROM order_item_slot WHERE order_item_id IN (SELECT id FROM order_item WHERE order_id = ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    public double sumHoursByDate(LocalDate date) throws SQLException {
        String sql = "SELECT COALESCE(SUM(assigned_hours), 0) FROM order_item_slot WHERE slot_date = ?";
        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        }
        return 0;
    }

    public List<LocalDate> findAvailableDates(LocalDate from, LocalDate to) throws SQLException {
        String sql = """
            SELECT d.slot_date, 8 - COALESCE(SUM(ois.assigned_hours), 0) as remaining
            FROM generate_series(?::date, ?::date, '1 day') AS d(slot_date)
            LEFT JOIN order_item_slot ois ON ois.slot_date = d.slot_date
            WHERE EXTRACT(DOW FROM d.slot_date) != 0
            GROUP BY d.slot_date
            HAVING 8 - COALESCE(SUM(ois.assigned_hours), 0) > 0
            ORDER BY d.slot_date
        """;
        List<LocalDate> dates = new ArrayList<>();
        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(from));
            ps.setDate(2, java.sql.Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) dates.add(rs.getDate("slot_date").toLocalDate());
            }
        }
        return dates;
    }

    public Map<LocalDate, Double> findAvailableDatesWithCapacity(LocalDate from, LocalDate to) throws SQLException {
        String sql = """
            SELECT d.slot_date, 8 - COALESCE(SUM(ois.assigned_hours), 0) as remaining
            FROM generate_series(?::date, ?::date, '1 day') AS d(slot_date)
            LEFT JOIN order_item_slot ois ON ois.slot_date = d.slot_date
            WHERE EXTRACT(DOW FROM d.slot_date) != 0
            GROUP BY d.slot_date
            HAVING 8 - COALESCE(SUM(ois.assigned_hours), 0) > 0
            ORDER BY d.slot_date
        """;
        Map<LocalDate, Double> map = new LinkedHashMap<>();
        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(from));
            ps.setDate(2, java.sql.Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getDate("slot_date").toLocalDate(), rs.getDouble("remaining"));
                }
            }
        }
        return map;
    }
}
