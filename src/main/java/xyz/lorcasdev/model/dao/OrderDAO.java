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
import xyz.lorcasdev.model.Order;
import xyz.lorcasdev.model.Quote;
import xyz.lorcasdev.model.enums.OrderStatus;
import xyz.lorcasdev.util.DatabaseConfig;

public class OrderDAO {
    public List<Order> findAll() throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT id, customer_id, quote_id, user_id, status, subtotal, discount_amount, total,
                   created_at, start_date, estimated_delivery_date
            FROM orders ORDER BY id
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order o = new Order(
                    rs.getInt("id"),
                    new Customer(rs.getInt("customer_id")),
                    new Quote(rs.getInt("quote_id")),
                    OrderStatus.fromDb(rs.getString("status")),
                    rs.getInt("subtotal"),
                    rs.getInt("discount_amount"),
                    rs.getInt("total"),
                    rs.getTimestamp("created_at").toLocalDateTime(),
                    rs.getTimestamp("start_date") != null ? rs.getTimestamp("start_date").toLocalDateTime() : null,
                    rs.getTimestamp("estimated_delivery_date") != null ? rs.getTimestamp("estimated_delivery_date").toLocalDateTime() : null
                );
                int uid = rs.getInt("user_id");
                if (!rs.wasNull()) o.setUserId(uid);
                list.add(o);
            }
        }
        return list;
    }

    public List<Order> findByUserId(int userId) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT id, customer_id, quote_id, user_id, status, subtotal, discount_amount, total,
                   created_at, start_date, estimated_delivery_date
            FROM orders WHERE user_id = ? ORDER BY id
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = new Order(
                        rs.getInt("id"),
                        new Customer(rs.getInt("customer_id")),
                        new Quote(rs.getInt("quote_id")),
                        OrderStatus.fromDb(rs.getString("status")),
                        rs.getInt("subtotal"),
                        rs.getInt("discount_amount"),
                        rs.getInt("total"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("start_date") != null ? rs.getTimestamp("start_date").toLocalDateTime() : null,
                        rs.getTimestamp("estimated_delivery_date") != null ? rs.getTimestamp("estimated_delivery_date").toLocalDateTime() : null
                    );
                    int uid = rs.getInt("user_id");
                    if (!rs.wasNull()) o.setUserId(uid);
                    list.add(o);
                }
            }
        }
        return list;
    }

    public Order findById(int id) throws SQLException {
        String sql = """
            SELECT id, customer_id, quote_id, user_id, status, subtotal, discount_amount, total,
                   created_at, start_date, estimated_delivery_date
            FROM orders WHERE id = ?
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order o = new Order(
                        rs.getInt("id"),
                        new Customer(rs.getInt("customer_id")),
                        new Quote(rs.getInt("quote_id")),
                        OrderStatus.fromDb(rs.getString("status")),
                        rs.getInt("subtotal"),
                        rs.getInt("discount_amount"),
                        rs.getInt("total"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("start_date") != null ? rs.getTimestamp("start_date").toLocalDateTime() : null,
                        rs.getTimestamp("estimated_delivery_date") != null ? rs.getTimestamp("estimated_delivery_date").toLocalDateTime() : null
                    );
                    int uid = rs.getInt("user_id");
                    if (!rs.wasNull()) o.setUserId(uid);
                    return o;
                }
            }
        }
        return null;
    }

    public int save(Order order) throws SQLException {
        try (Connection con = DatabaseConfig.getInstance().getConexion()) {
            return save(con, order);
        }
    }

    public int save(Connection con, Order order) throws SQLException {
        String sql = """
            INSERT INTO orders (customer_id, quote_id, user_id, status, subtotal, discount_amount, total,
                                start_date, estimated_delivery_date)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, order.getCustomer().getId());
            ps.setInt(2, order.getQuote().getId());
            if (order.getUserId() > 0) {
                ps.setInt(3, order.getUserId());
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }
            ps.setObject(4, order.getStatus().toDb(), java.sql.Types.OTHER);
            ps.setInt(5, order.getSubtotal());
            ps.setInt(6, order.getDiscountAmount());
            ps.setInt(7, order.getTotal());
            ps.setTimestamp(8, order.getStartDate() != null ? java.sql.Timestamp.valueOf(order.getStartDate()) : null);
            ps.setTimestamp(9, order.getEstimatedDeliveryDate() != null ? java.sql.Timestamp.valueOf(order.getEstimatedDeliveryDate()) : null);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("No se obtuvo el id generado para order");
    }

    public void update(Order order) throws SQLException {
        String sql = """
            UPDATE orders SET customer_id = ?, quote_id = ?, status = ?, subtotal = ?,
                   discount_amount = ?, total = ?, start_date = ?, estimated_delivery_date = ?
            WHERE id = ?
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, order.getCustomer().getId());
            ps.setInt(2, order.getQuote().getId());
            ps.setObject(3, order.getStatus().toDb(), java.sql.Types.OTHER);
            ps.setInt(4, order.getSubtotal());
            ps.setInt(5, order.getDiscountAmount());
            ps.setInt(6, order.getTotal());
            ps.setTimestamp(7, order.getStartDate() != null ? java.sql.Timestamp.valueOf(order.getStartDate()) : null);
            ps.setTimestamp(8, order.getEstimatedDeliveryDate() != null ? java.sql.Timestamp.valueOf(order.getEstimatedDeliveryDate()) : null);
            ps.setInt(9, order.getId());
            ps.executeUpdate();
        }
    }

    public void updateStatus(int id, OrderStatus status) throws SQLException {
        try (Connection con = DatabaseConfig.getInstance().getConexion()) {
            updateStatus(con, id, status);
        }
    }

    public void updateStatus(Connection con, int id, OrderStatus status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, status.toDb(), java.sql.Types.OTHER);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public Map<Integer, Double> findTotalHoursByOrderIds(List<Integer> orderIds) throws SQLException {
        Map<Integer, Double> map = new HashMap<>();
        if (orderIds.isEmpty()) return map;

        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < orderIds.size(); i++) {
            placeholders.append(i > 0 ? "," : "").append("?");
        }

        String sql = "SELECT order_id, COALESCE(SUM(estimated_hours), 0) AS total_hours FROM order_item WHERE order_id IN (" + placeholders + ") GROUP BY order_id";

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < orderIds.size(); i++) {
                ps.setInt(i + 1, orderIds.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt("order_id"), rs.getDouble("total_hours"));
                }
            }
        }
        return map;
    }
}
