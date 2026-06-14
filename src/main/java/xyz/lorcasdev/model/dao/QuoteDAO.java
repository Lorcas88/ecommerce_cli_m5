package xyz.lorcasdev.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import xyz.lorcasdev.model.Customer;
import xyz.lorcasdev.model.Quote;
import xyz.lorcasdev.model.enums.DiscountType;
import xyz.lorcasdev.model.enums.QuoteStatus;
import xyz.lorcasdev.util.DatabaseConfig;

public class QuoteDAO {
    public List<Quote> findAll() throws SQLException {
        List<Quote> list = new ArrayList<>();
        String sql = """
            SELECT id, customer_id, user_id, guest_name, guest_email, guest_phone,
                   status, discount_type, discount_value, discount_amount,
                   subtotal, total, estimated_hours, created_at, valid_until
            FROM quote ORDER BY id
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

    public List<Quote> findByUserId(int userId) throws SQLException {
        List<Quote> list = new ArrayList<>();
        String sql = """
            SELECT id, customer_id, user_id, guest_name, guest_email, guest_phone,
                   status, discount_type, discount_value, discount_amount,
                   subtotal, total, estimated_hours, created_at, valid_until
            FROM quote WHERE user_id = ? ORDER BY id
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
        	while (rs.next()) {
                    list.add(mapRow(rs));
        	}
            }
        }
        return list;
    }

    public Quote findById(int id) throws SQLException {
        String sql = """
            SELECT id, customer_id, user_id, guest_name, guest_email, guest_phone,
                   status, discount_type, discount_value, discount_amount,
                   subtotal, total, estimated_hours, created_at, valid_until
            FROM quote WHERE id = ?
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

    private Quote mapRow(ResultSet rs) throws SQLException {
        Customer customer = null;
        int customerId = rs.getInt("customer_id");
        if (!rs.wasNull()) {
            customer = new Customer(customerId);
        }

        Quote q = new Quote(
            rs.getInt("id"),
            customer,
            rs.getString("guest_name"),
            rs.getString("guest_email"),
            rs.getString("guest_phone"),
            QuoteStatus.fromDb(rs.getString("status")),
            DiscountType.fromDb(rs.getString("discount_type")),
            rs.getInt("discount_value"),
            rs.getInt("discount_amount"),
            rs.getInt("subtotal"),
            rs.getInt("total"),
            rs.getDouble("estimated_hours"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("valid_until").toLocalDateTime()
        );
        
        int userId = rs.getInt("user_id");
        if (!rs.wasNull()) q.setUserId(userId);
        
        return q;
    }

    public int save(Quote quote) throws SQLException {
        try (Connection con = DatabaseConfig.getInstance().getConexion()) {
            return save(con, quote);
        }
    }

    public int save(Connection con, Quote quote) throws SQLException {
        String sql = """
            INSERT INTO quote (customer_id, user_id, guest_name, guest_email, guest_phone,
                               status, discount_type, discount_value, discount_amount,
                               subtotal, total, estimated_hours, valid_until)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (quote.getCustomer() != null) {
                ps.setInt(1, quote.getCustomer().getId());
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
            }
            if (quote.getUserId() > 0) {
                ps.setInt(2, quote.getUserId());
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            ps.setString(3, quote.getGuestName());
            ps.setString(4, quote.getGuestEmail());
            ps.setString(5, quote.getGuestPhone());
            ps.setObject(6, quote.getStatus().toDb(), java.sql.Types.OTHER);
            ps.setObject(7, quote.getDiscountType().toDb(), java.sql.Types.OTHER);
            ps.setInt(8, quote.getDiscountValue());
            ps.setInt(9, quote.getDiscountAmount());
            ps.setInt(10, quote.getSubtotal());
            ps.setInt(11, quote.getTotal());
            ps.setDouble(12, quote.getEstimatedHours());
            ps.setTimestamp(13, quote.getValidUntil() != null ? java.sql.Timestamp.valueOf(quote.getValidUntil()) : null);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("No se obtuvo el id generado para quote");
    }

    public void updateStatus(int id, QuoteStatus status) throws SQLException {
        try (Connection con = DatabaseConfig.getInstance().getConexion()) {
            updateStatus(con, id, status);
        }
    }

    public void updateStatus(Connection con, int id, QuoteStatus status) throws SQLException {
        String sql = "UPDATE quote SET status = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, status.toDb(), java.sql.Types.OTHER);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
    public void update(Quote quote) throws SQLException {
        String sql = """
            UPDATE quote SET customer_id = ?, guest_name = ?, guest_email = ?, guest_phone = ?,
                   status = ?, discount_type = ?, discount_value = ?, discount_amount = ?,
                   subtotal = ?, total = ?, estimated_hours = ?, valid_until = ?
            WHERE id = ?
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (quote.getCustomer() != null) {
                ps.setInt(1, quote.getCustomer().getId());
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
            }
            ps.setString(2, quote.getGuestName());
            ps.setString(3, quote.getGuestEmail());
            ps.setString(4, quote.getGuestPhone());
            ps.setObject(5, quote.getStatus().toDb(), java.sql.Types.OTHER);
            ps.setObject(6, quote.getDiscountType().toDb(), java.sql.Types.OTHER);
            ps.setInt(7, quote.getDiscountValue());
            ps.setInt(8, quote.getDiscountAmount());
            ps.setInt(9, quote.getSubtotal());
            ps.setInt(10, quote.getTotal());
            ps.setDouble(11, quote.getEstimatedHours());
            ps.setTimestamp(12, quote.getValidUntil() != null ? java.sql.Timestamp.valueOf(quote.getValidUntil()) : null);
            ps.setInt(13, quote.getId());
            ps.executeUpdate();
        }
    }

    public int expireStaleDrafts() throws SQLException {
        String sql = """
            UPDATE quote SET status = 'expired'
            WHERE status = 'draft' AND valid_until < CURRENT_TIMESTAMP
        """;

        try (Connection con = DatabaseConfig.getInstance().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return ps.executeUpdate();
        }
    }
}
