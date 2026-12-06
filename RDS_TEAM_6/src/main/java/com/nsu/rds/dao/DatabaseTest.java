package com.nsu.rds.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseTest {

    public static void main(String[] args) {

        String sql = "SELECT course_code, title, credits FROM courses";

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("Database connected successfully!");
            System.out.println("----------------------------------");

            while (rs.next()) {
                System.out.println(
                    rs.getString("course_code") + " | "
                    + rs.getString("title") + " | "
                    + rs.getBigDecimal("credits")
                );
            }

        } catch (Exception e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}