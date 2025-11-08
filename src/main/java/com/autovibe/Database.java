package com.autovibe;

import java.sql.*;

public class Database {
    private static Connection conn;

    static {
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:platesnap_us.db");
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS customers (plate TEXT PRIMARY KEY, customer_id TEXT, pm_id TEXT)");
            // Seed test data
            stmt.execute("INSERT OR IGNORE INTO customers VALUES ('ABC1234', 'cus_Test123', 'pm_1Card123')");
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static String getCustomerId(String plate) {
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT customer_id FROM customers WHERE plate = ?");
            ps.setString(1, plate);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString(1);
        } catch (Exception e) {}
        return null;
    }

    public static String getPaymentMethodId(String plate) {
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT pm_id FROM customers WHERE plate = ?");
            ps.setString(1, plate);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString(1);
        } catch (Exception e) {}
        return null;
    }
}
