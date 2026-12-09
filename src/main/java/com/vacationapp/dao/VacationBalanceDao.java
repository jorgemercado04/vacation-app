package com.vacationapp.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.vacationapp.model.VacationBalance;

public interface VacationBalanceDao {
    Optional<VacationBalance> findByUserAndYear(Connection connection, long userId, int year) throws SQLException;
    List<VacationBalance> findByUser(Connection connection, long userId) throws SQLException;
    void insert(Connection connection, VacationBalance balance) throws SQLException;
    void update(Connection connection, VacationBalance balance) throws SQLException;
}
