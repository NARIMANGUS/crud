package org.example.service;

import org.example.dao.ServerDao;
import org.example.model.Server;
import org.example.model.ServerQuery;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

// Бизнес-операции
public class ServerService {
    private final ServerDao dao;

    public ServerService(ServerDao dao) { this.dao = Objects.requireNonNull(dao); }

    public void create(Server server) { dao.create(Objects.requireNonNull(server)); }
    public Optional<Server> find(UUID id) { return dao.findByID(Objects.requireNonNull(id)); }
    public boolean update(Server server) { return dao.update(Objects.requireNonNull(server)); }
    public boolean delete(UUID id) { return dao.delete(Objects.requireNonNull(id)); }

    public Page search(ServerQuery query, int requestedPage, int pageSize) {
        if (pageSize < 1 || pageSize > 100 || requestedPage < 1)
            throw new IllegalArgumentException("Некорректные параметры страницы");
        long count = dao.count(query);
        long totalPages = count == 0 ? 1 : (count - 1) / pageSize + 1;
        int page = (int) Math.min(requestedPage, totalPages);
        return new Page(dao.findPage(query, pageSize, (long) (page - 1) * pageSize),
                page, totalPages, count);
    }

    public record Page(List<Server> servers, int number, long totalPages, long totalRecords) {
        public Page { servers = List.copyOf(servers); }
    }
}
