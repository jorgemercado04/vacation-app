package com.vacationapp.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.vacationapp.model.Department;

public interface DepartmentDao {
    Optional<Department> findById(Connection connection, long id) throws SQLException;
    Optional<Department> findByName(Connection connection, String name) throws SQLException;
    List<Department> findAll(Connection connection) throws SQLException;
    void insert(Connection connection, Department department) throws SQLException;
    void update(Connection connection, Department department) throws SQLException;
}
