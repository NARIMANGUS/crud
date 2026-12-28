package org.example.database;

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseConnection {
    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("CRUD_DB_URL",
                "jdbc:postgresql://127.0.0.1:5432/infrastructure?connectTimeout=5&socketTimeout=15");
        String user = System.getenv().getOrDefault("CRUD_DB_USER", "crud_user");
        String password = System.getenv().getOrDefault("CRUD_DB_PASSWORD", "crud_password");
        return DriverManager.getConnection(url, user, password);
    }
}
