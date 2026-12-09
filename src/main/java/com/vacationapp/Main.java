package com.vacationapp;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.vacationapp.dao.UserDao;
import com.vacationapp.dao.sqlite.SqliteUserDao;
import com.vacationapp.db.ConnectionFactory;
import com.vacationapp.db.DatabaseInitializer;
import com.vacationapp.model.User;

public class Main {

    public static void main(String[] args){
        ConnectionFactory connectionFactory = ConnectionFactory.fromEnvironment();
        new DatabaseInitializer(connectionFactory).initialize();

        UserDao userDao = new SqliteUserDao();

        try (Connection connection = connectionFactory.getConnection()){
            List<User> users = userDao.findAll(connection);
            System.out.println("Database ready: " + connectionFactory.getDbFile().toAbsolutePath() + " (" + users.size() + " users)");
            for (User user : users){
                System.out.println("  " + user.getEmployeeId() + "  " + user.getName() + "  [" + user.getRank().getName() + ", " + user.getDepartment().getDepName() + "]");
            }
        } catch (SQLException e){
            System.out.println("Could not read from the database: " + e.getMessage());
        }
    }
}
