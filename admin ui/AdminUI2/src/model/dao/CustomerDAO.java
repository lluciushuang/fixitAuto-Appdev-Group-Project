package model.dao;

import model.DatabaseConnection;
import model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CustomerDAO {

    public List<Customer> getAllActiveCustomers() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers WHERE status = 'active'";

        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                customers.add(new Customer(
                        rs.getString("customer_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("type"),
                        rs.getString("price_level_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Handle error
        }
        return customers;
    }

    public Customer getCustomerById(String customerId) {
        Customer customer = null;
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    customer = new Customer();
                    customer.setCustomerId(rs.getString("customer_id"));
                    customer.setName(rs.getString("name"));
                    customer.setPhone(rs.getString("phone"));
                    customer.setEmail(rs.getString("email"));
                    customer.setType(rs.getString("type"));
                    customer.setPriceLevelId(rs.getString("price_level_id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customer;
    }

    public void addCustomer(Customer customer) {
        String sql = "INSERT INTO customers (customer_id, name, phone, email, type, price_level_id) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customer.getCustomerId());
            pstmt.setString(2, customer.getName());
            pstmt.setString(3, customer.getPhone());
            pstmt.setString(4, customer.getEmail());
            pstmt.setString(5, customer.getType());
            pstmt.setString(6, customer.getPriceLevelId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateCustomer(Customer customer) {
        String sql = "UPDATE customers SET name = ?, phone = ?, email = ?, type = ?, price_level_id = ? WHERE customer_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getPhone());
            pstmt.setString(3, customer.getEmail());
            pstmt.setString(4, customer.getType());
            pstmt.setString(5, customer.getPriceLevelId());
            pstmt.setString(6, customer.getCustomerId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Delete adalah soft-delete (mengubah status)
    public void deleteCustomer(String customerId) {
        String sql = "UPDATE customers SET status = 'deleted' WHERE customer_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Tambahkan metode ini di dalam kelas CustomerDAO
    public Map<String, String> getAllCustomersAsMap() {
        Map<String, String> customersMap = new java.util.LinkedHashMap<>();
        String sql = "SELECT customer_id, name FROM customers WHERE status = 'active' ORDER BY name";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                customersMap.put(rs.getString("customer_id"), rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customersMap;
    }

    // Tambahkan metode ini di dalam kelas CustomerDAO

    public List<Customer> searchCustomersByName(String name) {
        List<Customer> customers = new ArrayList<>();
        // Menggunakan LIKE untuk pencarian yang fleksibel
        String sql = "SELECT customer_id, name, phone, email, type, price_level_id FROM customers WHERE status = 'active' AND name LIKE ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Tambahkan wildcard '%' agar query bisa mencari nama yang mengandung kata kunci
            pstmt.setString(1, "%" + name + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // Gunakan constructor yang sudah ada
                    customers.add(new Customer(
                            rs.getString("customer_id"),
                            rs.getString("name"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getString("type"),
                            rs.getString("price_level_id")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customers;
    }

    public String generateNextId() {
        String prefix = "CUST-";
        int nextNumber = 1;
        String sql = "SELECT COUNT(*) AS total_rows FROM customers";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                int totalRows = rs.getInt("total_rows");
                nextNumber = totalRows + 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Format angka menjadi 3 digit dengan nol di depan
        return String.format("%s%03d", prefix, nextNumber);
    }

}
