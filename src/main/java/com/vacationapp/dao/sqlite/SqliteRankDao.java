package com.vacationapp.dao.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.vacationapp.dao.RankDao;
import com.vacationapp.model.Rank;

public class SqliteRankDao implements RankDao {
    private static final String SELECT = "SELECT id, name, annual_vacation, can_manage_users, can_approve, description FROM ranks";

    @Override
    public Optional<Rank> findById(Connection connection, long id) throws SQLException{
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
    public Optional<Rank> findByName(Connection connection, String name) throws SQLException{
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
    public List<Rank> findAll(Connection connection) throws SQLException{
        List<Rank> ranks = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY id");
             ResultSet result = statement.executeQuery()){
            while (result.next()){
                ranks.add(mapRow(result));
            }
        }
        return ranks;
    }

    @Override
    public void insert(Connection connection, Rank rank) throws SQLException{
        String sql = "INSERT INTO ranks (name, annual_vacation, can_manage_users, can_approve, description) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            statement.setString(1, rank.getName());
            statement.setInt(2, rank.getAnnualVacation());
            statement.setInt(3, rank.canManageUsers() ? 1 : 0);
            statement.setInt(4, rank.getCanApprove() ? 1 : 0);
            statement.setString(5, rank.getDescription());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()){
                keys.next();
                rank.setId(keys.getLong(1));
            }
        }
    }

    @Override
    public void update(Connection connection, Rank rank) throws SQLException{
        String sql = "UPDATE ranks SET name = ?, annual_vacation = ?, can_manage_users = ?, can_approve = ?, description = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, rank.getName());
            statement.setInt(2, rank.getAnnualVacation());
            statement.setInt(3, rank.canManageUsers() ? 1 : 0);
            statement.setInt(4, rank.getCanApprove() ? 1 : 0);
            statement.setString(5, rank.getDescription());
            statement.setLong(6, rank.getId());
            if (statement.executeUpdate() == 0){
                throw new SQLException("No rank with id " + rank.getId());
            }
        }
    }

    private Rank mapRow(ResultSet result) throws SQLException{
        Rank rank = new Rank(
            result.getString("name"),
            result.getInt("annual_vacation"),
            result.getInt("can_manage_users") == 1,
            result.getString("description"),
            result.getInt("can_approve") == 1
        );
        rank.setId(result.getLong("id"));
        return rank;
    }
}
