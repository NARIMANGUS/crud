package org.example.dao;

import org.example.model.Server;
import org.example.model.ServerQuery;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface ServerDao {

    List<Server> findAll();

    void create (Server server);

    Optional<Server> findByID(UUID id);

    boolean update(Server server);

    boolean delete(UUID id);

    List<Server> findByName(String name);

    List<Server> findPage(ServerQuery query, int limit, long offset);

    long count(ServerQuery query);

}
