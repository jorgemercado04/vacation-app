package com.vacationapp.dao.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.vacationapp.dao.UserDao;
import com.vacationapp.model.Department;
import com.vacationapp.model.Rank;
import com.vacationapp.model.User;

public class SqliteUserDao implements UserDao {
    private static final String SELECT =
        "SELECT u.id, u.employee_id, u.full_name, u.email, u.password_hash, u.is_active, u.hire_date, u.phone, " +
        "r.id AS rank_id, r.name AS rank_name, r.annual_vacation, r.can_manage_users, r.can_approve, r.description AS rank_description, " +
        "d.id AS department_id, d.name AS department_name " +
        "FROM users u " +
        "JOIN ranks r ON r.id = u.rank_id " +
        "JOIN departments d ON d.id = u.department_id";

    @Override
    public Optional<User> findById(Connection connection, long id) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE u.id = ?")){
            statement.setLong(1, id);
            return findOne(statement);
        }
    }

    @Override
    public Optional<User> findByEmployeeId(Connection connection, String employeeId) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE u.employee_id = ?")){
            statement.setString(1, employeeId);
            return findOne(statement);
        }
    }

    @Override
    public Optional<User> findByEmail(Connection connection, String email) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE u.email = ?")){
            statement.setString(1, email);
            return findOne(statement);
        }
    }

    @Override
    public List<User> findByDepartment(Connection connection, long departmentId) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE u.department_id = ? ORDER BY u.employee_id")){
            statement.setLong(1, departmentId);
            return findMany(statement);
        }
    }

    @Override
    public List<User> findAll(Connection connection) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY u.employee_id")){
            return findMany(statement);
        }
    }

    @Override
    public void insert(Connection connection, User user) throws SQLException{
        String sql = "INSERT INTO users (employee_id, full_name, email, password_hash, is_active, hire_date, phone, rank_id, department_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            fillColumns(statement, user);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()){
                keys.next();
                user.setId(keys.getLong(1));
            }
        }
    }

    @Override
    public void update(Connection connection, User user) throws SQLException{
        String sql = "UPDATE users SET employee_id = ?, full_name = ?, email = ?, password_hash = ?, is_active = ?, " +
                     "hire_date = ?, phone = ?, rank_id = ?, department_id = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)){
            fillColumns(statement, user);
            statement.setLong(10, user.getId());
            if (statement.executeUpdate() == 0){
                throw new SQLException("No user with id " + user.getId());
            }
        }
    }

    private void fillColumns(PreparedStatement statement, User user) throws SQLException{
        if (user.getRank() == null || user.getRank().getId() == null){
            throw new SQLException("User " + user.getEmployeeId() + " needs a saved rank");
        }
        if (user.getDepartment() == null || user.getDepartment().getId() == null){
            throw new SQLException("User " + user.getEmployeeId() + " needs a saved department");
        }
        statement.setString(1, user.getEmployeeId());
        statement.setString(2, user.getName());
        statement.setString(3, user.getEmail());
        statement.setString(4, user.getPasswordHash());
        statement.setInt(5, user.getIsActive() ? 1 : 0);
        statement.setString(6, user.getHireDate().toString());
        statement.setString(7, user.getPhone());
        statement.setLong(8, user.getRank().getId());
        statement.setLong(9, user.getDepartment().getId());
    }

    private Optional<User> findOne(PreparedStatement statement) throws SQLException{
        try (ResultSet result = statement.executeQuery()){
            if (result.next()){
                return Optional.of(mapRow(result));
            }
            return Optional.empty();
        }
    }

    private List<User> findMany(PreparedStatement statement) throws SQLException{
        List<User> users = new ArrayList<>();
        try (ResultSet result = statement.executeQuery()){
            while (result.next()){
                users.add(mapRow(result));
            }
        }
        return users;
    }

    private User mapRow(ResultSet result) throws SQLException{
        Rank rank = new Rank(
            result.getString("rank_name"),
            result.getInt("annual_vacation"),
            result.getInt("can_manage_users") == 1,
            result.getString("rank_description"),
            result.getInt("can_approve") == 1
        );
        rank.setId(result.getLong("rank_id"));

        Department department = new Department(result.getString("department_name"));
        department.setId(result.getLong("department_id"));

        User user = new User(
            result.getString("full_name"),
            result.getString("email"),
            result.getString("employee_id"),
            LocalDate.parse(result.getString("hire_date")),
            result.getString("phone")
        );
        user.setId(result.getLong("id"));
        user.setPasswordHash(result.getString("password_hash"));
        user.setIsActive(result.getInt("is_active") == 1);
        user.setRank(rank);
        user.setDepartment(department);
        return user;
    }
}
