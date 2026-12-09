package com.vacationapp.dao.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.vacationapp.dao.DepartmentDao;
import com.vacationapp.model.Department;

public class SqliteDepartmentDao implements DepartmentDao {
    private static final String SELECT = "SELECT id, name FROM departments";

    @Override
    public Optional<Department> findById(Connection connection, long id) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE id = ?")){
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()){
                if (result.next()){
                    return Optional.of(mapRow(result));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public Optional<Department> findByName(Connection connection, String name) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE name = ?")){
            statement.setString(1, name);
            try (ResultSet result = statement.executeQuery()){
                if (result.next()){
                    return Optional.of(mapRow(result));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Department> findAll(Connection connection) throws SQLException{
        List<Department> departments = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY name");
             ResultSet result = statement.executeQuery()){
            while (result.next()){
                departments.add(mapRow(result));
            }
        }
        return departments;
    }

    @Override
    public void insert(Connection connection, Department department) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO departments (name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)){
            statement.setString(1, department.getDepName());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()){
                keys.next();
                department.setId(keys.getLong(1));
            }
        }
    }

    @Override
    public void update(Connection connection, Department department) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement("UPDATE departments SET name = ? WHERE id = ?")){
            statement.setString(1, department.getDepName());
            statement.setLong(2, department.getId());
            if (statement.executeUpdate() == 0){
                throw new SQLException("No department with id " + department.getId());
            }
        }
    }

    private Department mapRow(ResultSet result) throws SQLException{
        Department department = new Department(result.getString("name"));
        department.setId(result.getLong("id"));
        return department;
    }
}
