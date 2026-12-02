package main.java.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class PostgreSQLConnection {

    private static final String URL = env("URIDE_DB_URL", "jdbc:postgresql://localhost:5432/uride");
    private static final String USER = env("URIDE_DB_USER", "postgres");
    private static final String PASSWORD = env("URIDE_DB_PASSWORD", "hanna");

    private PostgreSQLConnection() { }

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC Driver tidak ditemukan. Pastikan lib/postgresql-42.7.14.jar ada di Referenced Libraries.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
