package com.vacationapp.db;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConnectionFactory {
    public static final String ENV_VAR = "VACATION_DB_PATH";
    public static final String DEFAULT_PATH = "data/vacation.db";

    private Path dbFile;

    public ConnectionFactory (Path dbFile){
        if (dbFile == null){
            throw new IllegalArgumentException ("Database file path is required");
        }
        this.dbFile = dbFile;
    }

    public static ConnectionFactory fromEnvironment(){
        String path = System.getenv(ENV_VAR);
        if (path == null || path.isBlank()){
            path = DEFAULT_PATH;
        }
        return new ConnectionFactory(Path.of(path));
    }

    public Path getDbFile(){return dbFile;}

    public Connection getConnection() throws SQLException{
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile);
        try (Statement statement = connection.createStatement()){
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e){
            connection.close();
            throw e;
        }
        return connection;
    }
}
