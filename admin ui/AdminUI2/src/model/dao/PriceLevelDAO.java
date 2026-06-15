package model.dao;

import model.DatabaseConnection;
import model.PriceLevel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PriceLevelDAO {
    // Mengambil semua price level yang aktif dalam bentuk Map<ID, Nama>
    public Map<String, String> getAllActivePriceLevels() {
        Map<String, String> priceLevels = new java.util.LinkedHashMap<>();
        String sql = "SELECT price_level_id, level_name FROM price_levels WHERE status = 'active' ORDER BY level_name";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                priceLevels.put(rs.getString("price_level_id"), rs.getString("level_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return priceLevels;
    }
}