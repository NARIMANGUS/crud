package org.example;

import org.example.database.DatabaseConnection;
import org.example.model.Server;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.ZoneOffset;

public class Main {
    public static void main(String[] args) {
        Server server = new Server(
                "127.0.0.1", "2001:db8::1", "Local", "-", "LV",
                "Anton Levin", 4, 2048, 15,
                new BigDecimal("4.99"),
                Server.ServerStatus.ONLINE
        );
        String sql = """
                INSERT INTO servers (id, ipv4_address, ipv6_address, name,
                 description, country, provider, cpu_cores, ram_mb, disk_gb,
                  monthly_cost, status, created_at, updated_at) 
                VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;
        String sql1 = "SELECT * FROM servers";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (connection.isValid(5)) {
                System.out.println("Подключение успешно");
            }
            statement.setObject(1 , server.getId());
            statement.setString(2, server.getIpv4Address());
            statement.setString(3, server.getIpv6Address());
            statement.setString(4, server.getName());
            statement.setString(5, server.getDescription());
            statement.setString(6, server.getCountry());
            statement.setString(7, server.getProvider());
            statement.setInt(8, server.getCpuCores());
            statement.setInt(9, server.getRamMb());
            statement.setInt(10, server.getDiskGb());
            statement.setBigDecimal(11, server.getMonthlyCost());
            statement.setString(12, server.getStatus().name());
            statement.setObject(13, server.getCreatedAt().atOffset(ZoneOffset.UTC));
            statement.setObject(14, server.getUpdatedAt().atOffset(ZoneOffset.UTC));
            int affectedRows = statement.executeUpdate();
            System.out.println("Добавлено записей: " + affectedRows);


        } catch (SQLException e) {
            System.out.println("Ошибка " + e.getMessage());
        }

    }
}