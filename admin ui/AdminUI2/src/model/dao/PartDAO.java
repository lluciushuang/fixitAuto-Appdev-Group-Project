package model.dao;

import model.DatabaseConnection;
import model.Part;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PartDAO {

    public List<Part> getAllActiveParts() {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT p.part_id, p.part_name, pc.name AS category_name, p.price, p.stock " +
                "FROM parts p JOIN part_categories pc ON p.category_id = pc.category_id " +
                "WHERE p.status = 'active' ORDER BY pc.name, p.part_name";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Part part = new Part();
                part.setPartId(rs.getString("part_id"));
                part.setPartName(rs.getString("part_name"));
                part.setCategoryName(rs.getString("category_name"));
                part.setPrice(rs.getBigDecimal("price"));
                part.setStock(rs.getInt("stock"));
                parts.add(part);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return parts;
    }

    public List<Part> searchPartsByName(String name) {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT p.part_id, p.part_name, pc.name AS category_name, p.price, p.stock " +
                "FROM parts p JOIN part_categories pc ON p.category_id = pc.category_id " +
                "WHERE p.status = 'active' AND p.part_name LIKE ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + name + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Part part = new Part();
                    part.setPartId(rs.getString("part_id"));
                    part.setPartName(rs.getString("part_name"));
                    part.setCategoryName(rs.getString("category_name"));
                    part.setPrice(rs.getBigDecimal("price"));
                    part.setStock(rs.getInt("stock"));
                    parts.add(part);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return parts;
    }

    public Part getPartById(String partId) {
        Part part = null;
        String sql = "SELECT * FROM parts WHERE part_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, partId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    part = new Part();
                    part.setPartId(rs.getString("part_id"));
                    part.setPartName(rs.getString("part_name"));
                    part.setCategoryId(rs.getString("category_id"));
                    part.setPrice(rs.getBigDecimal("price"));
                    part.setStock(rs.getInt("stock"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return part;
    }

    public List<Part> getLowStockParts(int threshold) {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT part_id, part_name, stock FROM parts WHERE status = 'active' AND stock < ? ORDER BY stock ASC";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, threshold);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Part part = new Part();
                    part.setPartId(rs.getString("part_id"));
                    part.setPartName(rs.getString("part_name"));
                    part.setStock(rs.getInt("stock"));
                    parts.add(part);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return parts;
    }

    public void addPart(Part part) {
        String sql = "INSERT INTO parts (part_id, part_name, category_id, price, stock, status) VALUES (?, ?, ?, ?, ?, 'active')";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, part.getPartId());
            pstmt.setString(2, part.getPartName());
            pstmt.setString(3, part.getCategoryId());
            pstmt.setBigDecimal(4, part.getPrice());
            pstmt.setInt(5, part.getStock());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updatePart(Part part) {
        String sql = "UPDATE parts SET part_name = ?, category_id = ?, price = ?, stock = ? WHERE part_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, part.getPartName());
            pstmt.setString(2, part.getCategoryId());
            pstmt.setBigDecimal(3, part.getPrice());
            pstmt.setInt(4, part.getStock());
            pstmt.setString(5, part.getPartId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deletePart(String partId) {
        String sql = "UPDATE parts SET status = 'deleted' WHERE part_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, partId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Map<String, Part> getPartsByCategoryIdAsMap(String categoryId) {
        Map<String, Part> parts = new LinkedHashMap<>();
        String sql = "SELECT * FROM parts WHERE status = 'active' AND category_id = ?";
        Connection conn = DatabaseConnection.getConnection();

        // ==========================================================
        // BAGIAN INI YANG DILENGKAPI
        // ==========================================================
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, categoryId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Part part = new Part();
                    part.setPartId(rs.getString("part_id"));
                    part.setPartName(rs.getString("part_name"));
                    part.setCategoryId(rs.getString("category_id"));
                    part.setPrice(rs.getBigDecimal("price"));
                    part.setStock(rs.getInt("stock"));

                    // Masukkan ke map dengan ID sebagai kunci
                    parts.put(part.getPartId(), part);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return parts;
    }

    public void updateStock(Connection conn, String partId, int quantityChange) throws SQLException {
        // quantityChange bisa positif (mengembalikan stok) atau negatif (mengurangi stok)
        if (quantityChange == 0) return; // Tidak ada yang diubah
        String sql = "UPDATE parts SET stock = stock + ? WHERE part_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, quantityChange);
            pstmt.setString(2, partId);
            pstmt.executeUpdate();
        }
    }
    // Format: P-013 (Prefix: P-, 3 digit)
    public String generateNextId() {
        String prefix = "P-";
        int nextNumber = 1;
        String sql = "SELECT COUNT(*) AS total_rows FROM parts";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) nextNumber = rs.getInt("total_rows") + 1;
        } catch (SQLException e) { e.printStackTrace(); }
        return String.format("%s%03d", prefix, nextNumber);
    }
}