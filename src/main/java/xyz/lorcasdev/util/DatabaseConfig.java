package xyz.lorcasdev.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String URL = "jdbc:postgresql://localhost:5432/lorcasdev_dev";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "P@ssw0rdT00r";

    private static DatabaseConfig instance;

    private DatabaseConfig() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver de la base de datos no encontrado: " + e.getMessage());
        }
    }

    public static DatabaseConfig getInstance() throws SQLException {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    public Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
