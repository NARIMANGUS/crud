package org.example.database;


import java.sql.DriverManager;
import java.sql.Connection;

public class DatabaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/infrastructure";
    private static final String USER = "crud_user";
    private static final String PASSWORD = "crud_password";


    public static Connection getConnection() throws java.sql.SQLException
    {
       return DriverManager.getConnection(URL, USER, PASSWORD);

    }
}
