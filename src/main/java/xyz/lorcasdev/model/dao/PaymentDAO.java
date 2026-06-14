package xyz.lorcasdev.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import xyz.lorcasdev.model.Order;
import xyz.lorcasdev.model.Payment;
import xyz.lorcasdev.model.Quote;
import xyz.lorcasdev.model.enums.PaymentMethod;
import xyz.lorcasdev.model.enums.PaymentMilestone;
import xyz.lorcasdev.model.enums.PaymentStatus;
import xyz.lorcasdev.util.DatabaseConfig;

public class PaymentDAO {

    private Payment mapRow(ResultSet rs) throws SQLException {
        Payment p = new Payment(
            rs.getInt("id"),
            new Order(rs.getInt("order_id")),
            null,
            rs.getTimestamp("payment_date").toLocalDateTime(),
            rs.getInt("amount"),
            PaymentMethod.fromDb(rs.getString("payment_method")),
            PaymentStatus.fromDb(rs.getString("status")),
            PaymentMilestone.fromDb(rs.getString("milestone")),
            rs.getDouble("percentage"),
            rs.getString("transaction_reference")
        );
        int quoteId = rs.getInt("quote_id");
        if (!rs.wasNull()) p.setQuote(new Quote(quoteId));
        return p;
    }

    public List<Payment> findAll() throws SQLException {
        List<Payment> list = new ArrayList<>();
        String sql = """
            SELECT id, order_id, quote_id, payment_date, amount, payment_method, status,
                   milestone, percentage, transaction_reference
            FROM payment ORDER BY id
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

    public Payment findById(int id) throws SQLException {
        String sql = """
            SELECT id, order_id, quote_id, payment_date, amount, payment_method, status,
                   milestone, percentage, transaction_reference
            FROM payment WHERE id = ?
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Payment> findByOrderId(int orderId) throws SQLException {
        List<Payment> list = new ArrayList<>();
        String sql = """
            SELECT id, order_id, quote_id, payment_date, amount, payment_method, status,
                   milestone, percentage, transaction_reference
            FROM payment WHERE order_id = ? ORDER BY id
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Payment findByOrderAndMilestone(int orderId, PaymentMilestone milestone) throws SQLException {
        String sql = """
            SELECT id, order_id, quote_id, payment_date, amount, payment_method, status,
                   milestone, percentage, transaction_reference
            FROM payment WHERE order_id = ? AND milestone = ?
            ORDER BY id DESC LIMIT 1
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setObject(2, milestone.toDb(), java.sql.Types.OTHER);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public int save(Payment payment) throws SQLException {
        String sql = """
            INSERT INTO payment (order_id, quote_id, payment_date, amount, payment_method,
                                 status, milestone, percentage, transaction_reference)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getOrder().getId());
            if (payment.getQuote() != null) {
                ps.setInt(2, payment.getQuote().getId());
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            ps.setTimestamp(3, java.sql.Timestamp.valueOf(payment.getPaymentDate()));
            ps.setInt(4, payment.getAmount());
            ps.setObject(5, payment.getPaymentMethod().toDb(), java.sql.Types.OTHER);
            ps.setObject(6, payment.getStatus().toDb(), java.sql.Types.OTHER);
            ps.setObject(7, payment.getMilestone().toDb(), java.sql.Types.OTHER);
            ps.setDouble(8, payment.getPercentage());
            ps.setString(9, payment.getTransactionReference());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("No se obtuvo el id generado para payment");
    }

    public void updateStatus(int id, PaymentStatus status) throws SQLException {
        try (Connection con = DatabaseConfig.getInstance().getConexion()) {
            updateStatus(con, id, status);
        }
    }

    public void updateStatus(Connection con, int id, PaymentStatus status) throws SQLException {
        String sql = "UPDATE payment SET status = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, status.toDb(), java.sql.Types.OTHER);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

}
