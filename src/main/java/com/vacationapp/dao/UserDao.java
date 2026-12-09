package com.vacationapp.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.vacationapp.model.User;

public interface UserDao {
    Optional<User> findById(Connection connection, long id) throws SQLException;
    Optional<User> findByEmployeeId(Connection connection, String employeeId) throws SQLException;
    Optional<User> findByEmail(Connection connection, String email) throws SQLException;
    List<User> findByDepartment(Connection connection, long departmentId) throws SQLException;
    List<User> findAll(Connection connection) throws SQLException;
    void insert(Connection connection, User user) throws SQLException;
    void update(Connection connection, User user) throws SQLException;
}
