package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/alpAnjing";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    private static Connection connection = null;

    private DatabaseConnection() {
    }


    public static Connection getConnection() {
        try {

            if (connection == null || connection.isClosed()) {
                System.out.println("Koneksi tidak ada atau sudah ditutup. Membuat koneksi baru...");
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Koneksi database baru berhasil dibuat!");
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException("Fatal: Gagal membuat koneksi ke database.", e);
        }
        return connection;
    }


    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Koneksi database berhasil ditutup.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}