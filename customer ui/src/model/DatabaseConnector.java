package model;

import javax.swing.JOptionPane;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DatabaseConnector {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/alpAnjing";
    private static final String USER = "root";
    private static final String PASS = "root";

    private static Connection connection;


    private DatabaseConnector() {}


    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {

                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, USER, PASS);
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Tidak dapat terhubung ke database: " + e.getMessage(), "Koneksi Gagal", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        return connection;
    }
}
