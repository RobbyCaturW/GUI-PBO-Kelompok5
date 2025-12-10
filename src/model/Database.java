package model;

import java.sql.Connection;
import java.sql.DriverManager;

public class Database {

    private static final String URL = "jdbc:postgresql://localhost:5432/todolist";
    private static final String USER = "postgres";   // ganti dengan user kamu
    private static final String PASS = "12345678)";      // ganti dengan password kamu

    public static Connection getConnection() {
        try {
            // Pastikan driver postgresql sudah ada di classpath
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
