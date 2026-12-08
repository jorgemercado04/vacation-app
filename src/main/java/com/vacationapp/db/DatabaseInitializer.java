package com.vacationapp.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    private ConnectionFactory connectionFactory;

    public DatabaseInitializer (ConnectionFactory connectionFactory){
        this.connectionFactory = connectionFactory;
    }

    public void initialize(){
        try {
            createFolder();
            try (Connection connection = connectionFactory.getConnection()){
                try (Statement statement = connection.createStatement()){
                    statement.execute("PRAGMA journal_mode = WAL");
                }
                runScript(connection, "/schema.sql");
                if (isEmpty(connection)){
                    seed(connection);
                }
            }
        } catch (SQLException | IOException e){
            throw new IllegalStateException("Could not initialize database " + connectionFactory.getDbFile(), e);
        }
    }

    private void createFolder() throws IOException{
        Path folder = connectionFactory.getDbFile().toAbsolutePath().getParent();
        if (folder != null){
            Files.createDirectories(folder);
        }
    }

    private boolean isEmpty(Connection connection) throws SQLException{
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM users")){
            result.next();
            return result.getInt(1) == 0;
        }
    }

    private void seed(Connection connection) throws SQLException, IOException{
        connection.setAutoCommit(false);
        try {
            runScript(connection, "/seed.sql");
            connection.commit();
        } catch (SQLException | IOException e){
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private void runScript(Connection connection, String resourceName) throws SQLException, IOException{
        String script = readResource(resourceName);
        try (Statement statement = connection.createStatement()){
            for (String sql : script.split(";")){
                if (hasCode(sql)){
                    statement.execute(sql);
                }
            }
        }
    }

    private boolean hasCode(String sql){
        for (String line : sql.split("\\R")){
            String trimmed = line.strip();
            if (!trimmed.isEmpty() && !trimmed.startsWith("--")){
                return true;
            }
        }
        return false;
    }

    private String readResource(String resourceName) throws IOException{
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(resourceName)){
            if (in == null){
                throw new IOException("Resource not found on classpath: " + resourceName);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
