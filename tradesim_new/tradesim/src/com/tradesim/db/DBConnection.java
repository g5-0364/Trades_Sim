package com.tradesim.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Opens a connection to MySQL using the details in db.properties
public class DBConnection {

    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();
        try (FileInputStream file = new FileInputStream("db.properties")) {
            props.load(file);
        } catch (IOException e) {
            throw new SQLException("db.properties file not found in the project folder");
        }

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");
        return DriverManager.getConnection(url, user, password);
    }
}
