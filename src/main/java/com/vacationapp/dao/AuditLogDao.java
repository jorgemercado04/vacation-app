package com.vacationapp.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.vacationapp.model.AuditLog;

public interface AuditLogDao {
    void insert(Connection connection, AuditLog log) throws SQLException;
    List<AuditLog> findAll(Connection connection) throws SQLException;
}
