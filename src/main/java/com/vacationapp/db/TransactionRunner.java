package com.vacationapp.db;

import java.sql.Connection;
import java.sql.SQLException;

public class TransactionRunner {
    private ConnectionFactory connectionFactory;

    public interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    public interface Action {
        void run(Connection connection) throws SQLException;
    }

    public TransactionRunner (ConnectionFactory connectionFactory){
        this.connectionFactory = connectionFactory;
    }

    public <T> T call(Work<T> work){
        try (Connection connection = connectionFactory.getConnection()){
            connection.setAutoCommit(false);
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException e){
                connection.rollback();
                throw e;
            }
        } catch (SQLException e){
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
    }

    public void run(Action action){
        call(connection -> {
            action.run(connection);
            return null;
        });
    }
}
