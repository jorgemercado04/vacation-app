package com.vacationapp.dao.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.vacationapp.dao.UserDao;
import com.vacationapp.dao.VacationBalanceDao;
import com.vacationapp.model.User;
import com.vacationapp.model.VacationBalance;

public class SqliteVacationBalanceDao implements VacationBalanceDao {
    private static final String SELECT = "SELECT id, user_id, year, total_days, used_days, pending_days, carried_over_days, notes FROM vacation_balances";

    private UserDao userDao;

    public SqliteVacationBalanceDao(UserDao userDao){
        this.userDao = userDao;
    }

    @Override
    public Optional<VacationBalance> findByUserAndYear(Connection connection, long userId, int year) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE user_id = ? AND year = ?")){
            statement.setLong(1, userId);
            statement.setInt(2, year);
            try (ResultSet result = statement.executeQuery()){
                if (result.next()){
                    return Optional.of(mapRow(connection, result));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<VacationBalance> findByUser(Connection connection, long userId) throws SQLException{
        List<VacationBalance> balances = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE user_id = ? ORDER BY year")){
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()){
                while (result.next()){
                    balances.add(mapRow(connection, result));
                }
            }
        }
        return balances;
    }

    @Override
    public void insert(Connection connection, VacationBalance balance) throws SQLException{
        String sql = "INSERT INTO vacation_balances (user_id, year, total_days, used_days, pending_days, carried_over_days, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            if (balance.getOwner() == null || balance.getOwner().getId() == null){
                throw new SQLException("Balance for " + balance.getYear() + " needs a saved owner");
            }
            statement.setLong(1, balance.getOwner().getId());
            statement.setInt(2, balance.getYear());
            statement.setInt(3, balance.getTotalDays());
            statement.setInt(4, balance.getUsedDays());
            statement.setInt(5, balance.getPendingDays());
            statement.setInt(6, balance.getCarriedOverDays());
            statement.setString(7, balance.getNotes());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()){
                keys.next();
                balance.setId(keys.getLong(1));
            }
        }
    }

    @Override
    public void update(Connection connection, VacationBalance balance) throws SQLException{
        String sql = "UPDATE vacation_balances SET total_days = ?, used_days = ?, pending_days = ?, carried_over_days = ?, notes = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setInt(1, balance.getTotalDays());
            statement.setInt(2, balance.getUsedDays());
            statement.setInt(3, balance.getPendingDays());
            statement.setInt(4, balance.getCarriedOverDays());
            statement.setString(5, balance.getNotes());
            statement.setLong(6, balance.getId());
            if (statement.executeUpdate() == 0){
                throw new SQLException("No vacation balance with id " + balance.getId());
            }
        }
    }

    private VacationBalance mapRow(Connection connection, ResultSet result) throws SQLException{
        long userId = result.getLong("user_id");
        User owner = userDao.findById(connection, userId)
            .orElseThrow(() -> new SQLException("User " + userId + " not found"));

        VacationBalance balance = new VacationBalance(
            result.getInt("year"),
            result.getInt("total_days"),
            result.getInt("carried_over_days"),
            owner
        );
        balance.setId(result.getLong("id"));
        balance.setUsedDays(result.getInt("used_days"));
        balance.setPendingDays(result.getInt("pending_days"));
        balance.setNotes(result.getString("notes"));
        return balance;
    }
}
