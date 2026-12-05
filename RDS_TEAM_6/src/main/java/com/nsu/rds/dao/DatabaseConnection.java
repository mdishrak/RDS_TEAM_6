package com.nsu.rds.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/rds_team_6";

    private static final String USER = "postgres";

    public static Connection getConnection() throws SQLException {

        String password = System.getenv("RDS_DB_PASSWORD");

        if (password == null || password.isEmpty()) {
            throw new SQLException("Database password not configured.");
        }

        return DriverManager.getConnection(URL, USER, password);
    }
}