package booking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

final class BookingStore {
    static String user = System.getenv().getOrDefault("BOOKING_USER", "root");
    static String password = System.getenv("BOOKING_PASSWORD");

    private static Connection connect() throws SQLException {
        String port = System.getenv().getOrDefault("BOOKING_PORT", "3306");
        String url = "jdbc:mysql://127.0.0.1:" + port
                + "/vehicle_service_db?connectTimeout=5000&socketTimeout=10000";
        return DriverManager.getConnection(url, user, password);
    }

    static void insert(Booking b) throws SQLException {
        String sql = """
                INSERT INTO service_booking
                (customer_id, customer_name, phone_number, vehicle_registration,
                 vehicle_model, service_type, appointment_date, appointment_time)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection db = connect(); PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setString(1, b.customerId());
            ps.setString(2, b.name());
            ps.setString(3, b.phone());
            ps.setString(4, b.registration());
            ps.setString(5, b.model());
            ps.setString(6, b.service());
            ps.setDate(7, Date.valueOf(b.date()));
            ps.setString(8, b.time());
            if (ps.executeUpdate() != 1) throw new SQLException("Unexpected row count");
        }
    }

    static List<Booking> fetch() throws SQLException {
        String sql = """
                SELECT booking_id, customer_id, customer_name, phone_number, vehicle_registration,
                       vehicle_model, service_type, appointment_date, appointment_time
                FROM service_booking ORDER BY appointment_date, appointment_time, booking_id
                """;
        List<Booking> rows = new ArrayList<>();
        try (Connection db = connect(); PreparedStatement ps = db.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Booking(rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7),
                        rs.getDate(8).toLocalDate(), rs.getString(9)));
            }
        }
        return rows;
    }
}

