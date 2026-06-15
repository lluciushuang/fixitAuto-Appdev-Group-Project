package model.dao;

import model.DatabaseConnection;
import model.Technician;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class TechnicianDAO {

    public List<Technician> getAllActiveTechnicians() {
        List<Technician> technicians = new ArrayList<>();
        String sql = "SELECT technician_id, name, specialization FROM technicians " +
                "WHERE status = 'active' ORDER BY technician_id";

        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Technician tech = new Technician();
                tech.setTechnicianId(rs.getString("technician_id"));
                tech.setName(rs.getString("name"));
                tech.setSpecialization(rs.getString("specialization"));
                technicians.add(tech);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return technicians;
    }

    public List<Technician> searchTechniciansByName(String name) {
        List<Technician> technicians = new ArrayList<>();
        String sql = "SELECT * FROM technicians WHERE status = 'active' AND name LIKE ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + name + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Technician tech = new Technician();
                    tech.setTechnicianId(rs.getString("technician_id"));
                    tech.setName(rs.getString("name"));
                    tech.setSpecialization(rs.getString("specialization"));
                    technicians.add(tech);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return technicians;
    }

    public Technician getTechnicianById(String technicianId) {
        Technician tech = null;
        String sql = "SELECT * FROM technicians WHERE technician_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, technicianId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    tech = new Technician();
                    tech.setTechnicianId(rs.getString("technician_id"));
                    tech.setName(rs.getString("name"));
                    tech.setSpecialization(rs.getString("specialization"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tech;
    }

    public void addTechnician(Technician tech) {
        String sql = "INSERT INTO technicians (technician_id, name, specialization, status) VALUES (?, ?, ?, 'active')";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tech.getTechnicianId());
            pstmt.setString(2, tech.getName());
            pstmt.setString(3, tech.getSpecialization());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateTechnician(Technician tech) {
        String sql = "UPDATE technicians SET name = ?, specialization = ? WHERE technician_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tech.getName());
            pstmt.setString(2, tech.getSpecialization());
            pstmt.setString(3, tech.getTechnicianId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteTechnician(String technicianId) {
        String sql = "UPDATE technicians SET status = 'deleted' WHERE technician_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, technicianId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Tambahkan metode ini di dalam kelas TechnicianDAO
    public Map<String, String> getAllTechniciansAsMap() {
        Map<String, String> techniciansMap = new java.util.LinkedHashMap<>();
        String sql = "SELECT technician_id, name FROM technicians WHERE status = 'active' ORDER BY name";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                techniciansMap.put(rs.getString("technician_id"), rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return techniciansMap;
    }

    // Format: TECH-040 (Prefix: TECH-, 3 digit)
    public String generateNextId() {
        String prefix = "TECH-";
        int nextNumber = 1;
        String sql = "SELECT COUNT(*) AS total_rows FROM technicians";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) nextNumber = rs.getInt("total_rows") + 1;
        } catch (SQLException e) { e.printStackTrace(); }
        return String.format("%s%03d", prefix, nextNumber);
    }
}
