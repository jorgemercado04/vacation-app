package com.vacationapp.dao.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.vacationapp.dao.AuditLogDao;
import com.vacationapp.dao.UserDao;
import com.vacationapp.model.AuditActionType;
import com.vacationapp.model.AuditLog;
import com.vacationapp.model.User;

public class SqliteAuditLogDao implements AuditLogDao {
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private UserDao userDao;

    public SqliteAuditLogDao(UserDao userDao){
        this.userDao = userDao;
    }

    @Override
    public void insert(Connection connection, AuditLog log) throws SQLException{
        if (log.getPerformedBy() == null || log.getPerformedBy().getId() == null){
            throw new SQLException("Audit log needs a saved user in performedBy");
        }
        String sql = "INSERT INTO audit_logs (action_type, performed_at, description, performed_by) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            statement.setString(1, log.getActionType().name());
            statement.setString(2, log.getTimestamp().withNano(0).format(TIMESTAMP));
            statement.setString(3, log.getDescription());
            statement.setLong(4, log.getPerformedBy().getId());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()){
                keys.next();
                log.setId(keys.getLong(1));
            }
        }
    }

    @Override
    public List<AuditLog> findAll(Connection connection) throws SQLException{
        List<AuditLog> logs = new ArrayList<>();
        String sql = "SELECT id, action_type, performed_at, description, performed_by FROM audit_logs ORDER BY performed_at, id";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()){
            while (result.next()){
                logs.add(mapRow(connection, result));
            }
        }
        return logs;
    }

    private AuditLog mapRow(Connection connection, ResultSet result) throws SQLException{
        long userId = result.getLong("performed_by");
        User performedBy = userDao.findById(connection, userId)
            .orElseThrow(() -> new SQLException("User " + userId + " not found"));

        AuditLog log = new AuditLog();
        log.setId(result.getLong("id"));
        log.setActionType(AuditActionType.valueOf(result.getString("action_type")));
        log.setTimestamp(LocalDateTime.parse(result.getString("performed_at")));
        log.setDescription(result.getString("description"));
        log.setPerformedBy(performedBy);
        return log;
    }
}
