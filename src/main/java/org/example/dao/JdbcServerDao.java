package org.example.dao;

import org.example.database.DatabaseConnection;
import org.example.model.Server;
import org.example.model.ServerQuery;
import java.util.Objects;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcServerDao implements ServerDao {
    @FunctionalInterface
    public interface ConnectionFactory {
        Connection open() throws SQLException;
    }

    private final ConnectionFactory connections;

    public JdbcServerDao() {
        this(DatabaseConnection::getConnection);
    }

    public JdbcServerDao(ConnectionFactory connections) {
        this.connections = Objects.requireNonNull(connections);
    }

    @Override
    public void create(Server server) {

        String sql = """
                INSERT INTO servers (id, ipv4_address, ipv6_address, name,
                 description, country, provider, cpu_cores, ram_mb, disk_gb,
                  monthly_cost, status, created_at, updated_at) 
                VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;


        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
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
            statement.executeUpdate();


        } catch (SQLException e) {
            throw new DaoException("Ошибка sql", e);
        }
    }
    @Override
    public List <Server> findAll(){
        List<Server> serverList = new ArrayList<>();
        String sqlSelectAll =
                """
                SELECT * FROM servers ORDER BY created_at, id
                """;
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sqlSelectAll);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {

                Server server = mapRow(resultSet);

                serverList.add(server);

            }

        } catch (SQLException e) {
            throw new DaoException("Ошибка sql", e);
        }

        return serverList;
    }


    private Server mapRow(ResultSet resultSet) throws SQLException {

        UUID id = resultSet.getObject("id", UUID.class);
        String ipv4Address = resultSet.getString("ipv4_address");
        String ipv6Address = resultSet.getString("ipv6_address");
        String name = resultSet.getString("name");
        String description = resultSet.getString("description");
        String country = resultSet.getString("country");
        String provider = resultSet.getString("provider");
        int ramMb = resultSet.getInt("ram_mb");
        int cpuCores = resultSet.getInt("cpu_cores");
        int diskGb = resultSet.getInt("disk_gb");
        BigDecimal monthlyCost = resultSet.getBigDecimal("monthly_cost");
        Server.ServerStatus status = Server.ServerStatus.valueOf(
                resultSet.getString("status")
        );
        Instant createdAt = resultSet
                .getObject("created_at", OffsetDateTime.class)
                .toInstant();
        Instant updatedAt = resultSet
                .getObject("updated_at", OffsetDateTime.class)
                .toInstant();

        Server server = new Server(id, createdAt, ipv4Address, ipv6Address, name, description,
                country, provider, cpuCores, ramMb, diskGb,
                monthlyCost, status, updatedAt);

        return server;
    }

    @Override
    public Optional<Server> findByID(UUID id) {
        String sqlGetAllById =
                """
                SELECT * FROM servers WHERE id = ?
                """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sqlGetAllById)) {
            statement.setObject(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Server server = mapRow(resultSet);
                    return Optional.of(server);
                }
                else {
                    return Optional.empty();
                }

            }
        }catch (SQLException e) {
            throw new DaoException("Ошибка SQL", e);
        }
    }

    @Override
    public boolean update(Server server) {
        String sqlUpdate =
                """
                UPDATE servers
                SET
                   ipv4_address = ?, ipv6_address = ?, name = ?, description = ?,  country = ?, provider = ?,
                   cpu_cores = ?, ram_mb = ?,  disk_gb = ?, monthly_cost = ?,  status = ?, updated_at = ?
                WHERE id = ?; 
                """;
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sqlUpdate)) {
            statement.setString(1, server.getIpv4Address());
            statement.setString(2, server.getIpv6Address());
            statement.setString(3, server.getName());
            statement.setString(4, server.getDescription());
            statement.setString(5, server.getCountry());
            statement.setString(6, server.getProvider());
            statement.setInt(7, server.getCpuCores());
            statement.setInt(8, server.getRamMb());
            statement.setInt(9, server.getDiskGb());
            statement.setBigDecimal(10, server.getMonthlyCost());
            statement.setString(11, server.getStatus().name());
            statement.setObject(12, server.getUpdatedAt().atOffset(ZoneOffset.UTC));
            statement.setObject(13, server.getId());
            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            throw new DaoException("Sql ошибка", e);
        }
    }
    @Override
    public boolean delete(UUID id) {
        String sqlDelete =
                """
                DELETE FROM servers WHERE id = ?;
                """;
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sqlDelete)) {
            statement.setObject(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Ошибка sql", e);
        }
    }

    @Override
    public List<Server> findByName(String name) {
        return select(new ServerQuery(name, "", null, ServerQuery.Sort.NAME, false), null, 0);
    }

    @Override
    public List<Server> findPage(ServerQuery query, int limit, long offset) {
        if (limit < 1 || offset < 0) throw new IllegalArgumentException("Некорректная страница");
        return select(query, limit, offset);
    }

    private List<Server> select(ServerQuery query, Integer limit, long offset) {
        // Имена столбцов берутся только из enum, пользовательские значения — только через параметры.
        String sql = "SELECT * FROM servers" + where(query)
                + " ORDER BY " + query.sort().column() + (query.descending() ? " DESC" : " ASC")
                + ", id ASC" + (limit == null ? "" : " LIMIT ? OFFSET ?");
        List<Server> servers = new ArrayList<>();
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int index = bindFilters(statement, query);
            if (limit != null) {
                statement.setInt(index++, limit);
                statement.setLong(index, offset);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) servers.add(mapRow(resultSet));
            }
            return servers;
        } catch (SQLException e) {
            throw new DaoException("Не удалось получить список серверов", e);
        }
    }

    @Override
    public long count(ServerQuery query) {
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM servers" + where(query))) {
            bindFilters(statement, query);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getLong(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Не удалось подсчитать серверы", e);
        }
    }

    private String where(ServerQuery query) {
        List<String> conditions = new ArrayList<>();
        if (!query.name().isEmpty()) conditions.add("name ILIKE ? ESCAPE '!'");
        if (!query.country().isEmpty()) conditions.add("country ILIKE ? ESCAPE '!'");
        if (query.status() != null) conditions.add("status = ?");
        return conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
    }

    private int bindFilters(PreparedStatement statement, ServerQuery query) throws SQLException {
        int index = 1;
        if (!query.name().isEmpty()) statement.setString(index++, contains(query.name()));
        if (!query.country().isEmpty()) statement.setString(index++, contains(query.country()));
        if (query.status() != null) statement.setString(index++, query.status().name());
        return index;
    }

    private String contains(String value) {
        return "%" + value.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}