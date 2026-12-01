
package com.library.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:library.db";

    public static Connection getConnection() {

        try {
            Connection connection = DriverManager.getConnection(URL);

            connection.createStatement().execute("PRAGMA foreign_keys = ON");

            System.out.println("Database connected successfully!");

            return connection;

        } catch (SQLException e) {

            throw new RuntimeException("Database connection failed!", e);
        }
    }
}
