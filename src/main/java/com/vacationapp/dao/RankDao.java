package com.vacationapp.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.vacationapp.model.Rank;

public interface RankDao {
    Optional<Rank> findById(Connection connection, long id) throws SQLException;
    Optional<Rank> findByName(Connection connection, String name) throws SQLException;
    List<Rank> findAll(Connection connection) throws SQLException;
    void insert(Connection connection, Rank rank) throws SQLException;
    void update(Connection connection, Rank rank) throws SQLException;
}
