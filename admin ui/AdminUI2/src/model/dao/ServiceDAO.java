package model.dao;

import model.DatabaseConnection;
import model.Service;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ServiceDAO {

    public List<Service> getAllActiveServices() {
        List<Service> services = new ArrayList<>();
        String sql = "SELECT s.service_id, s.name, sc.name AS category_name, s.base_price " +
                "FROM services s JOIN service_categories sc ON s.category_id = sc.category_id " +
                "WHERE s.status = 'active' ORDER BY s.service_id";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Service service = new Service();
                service.setServiceId(rs.getString("service_id"));
                service.setName(rs.getString("name"));
                service.setCategoryName(rs.getString("category_name"));
                service.setBasePrice(rs.getBigDecimal("base_price"));
                services.add(service);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return services;
    }

    public List<Service> searchServicesByName(String name) {
        List<Service> services = new ArrayList<>();
        String sql = "SELECT s.service_id, s.name, sc.name AS category_name, s.base_price " +
                "FROM services s JOIN service_categories sc ON s.category_id = sc.category_id " +
                "WHERE s.status = 'active' AND s.name LIKE ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + name + "%");
            try(ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Service service = new Service();
                    service.setServiceId(rs.getString("service_id"));
                    service.setName(rs.getString("name"));
                    service.setCategoryName(rs.getString("category_name"));
                    service.setBasePrice(rs.getBigDecimal("base_price"));
                    services.add(service);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return services;
    }

    public Service getServiceById(String serviceId) {
        Service service = null;
        String sql = "SELECT * FROM services WHERE service_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, serviceId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    service = new Service();
                    service.setServiceId(rs.getString("service_id"));
                    service.setName(rs.getString("name"));
                    service.setCategoryId(rs.getString("category_id"));
                    service.setBasePrice(rs.getBigDecimal("base_price"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return service;
    }

    public void addService(Service service) {
        String sql = "INSERT INTO services (service_id, name, category_id, base_price, status) VALUES (?, ?, ?, ?, 'active')";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, service.getServiceId());
            pstmt.setString(2, service.getName());
            pstmt.setString(3, service.getCategoryId());
            pstmt.setBigDecimal(4, service.getBasePrice());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateService(Service service) {
        String sql = "UPDATE services SET name = ?, category_id = ?, base_price = ? WHERE service_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, service.getName());
            pstmt.setString(2, service.getCategoryId());
            pstmt.setBigDecimal(3, service.getBasePrice());
            pstmt.setString(4, service.getServiceId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteService(String serviceId) {
        String sql = "UPDATE services SET status = 'deleted' WHERE service_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, serviceId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Map<String, Service> getServicesByCategoryIdAsMap(String categoryId) {
        Map<String, Service> services = new java.util.LinkedHashMap<>();
        String sql = "SELECT * FROM services WHERE status = 'active' AND category_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, categoryId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Service s = new Service();
                    s.setServiceId(rs.getString("service_id"));
                    s.setName(rs.getString("name"));
                    s.setBasePrice(rs.getBigDecimal("base_price"));
                    services.put(s.getServiceId(), s);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return services;
    }
    // Format: SVC-033 (Prefix: SVC-, 3 digit)
    public String generateNextId() {
        String prefix = "SVC-";
        int nextNumber = 1;
        String sql = "SELECT COUNT(*) AS total_rows FROM services";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) nextNumber = rs.getInt("total_rows") + 1;
        } catch (SQLException e) { e.printStackTrace(); }
        return String.format("%s%03d", prefix, nextNumber);
    }
}