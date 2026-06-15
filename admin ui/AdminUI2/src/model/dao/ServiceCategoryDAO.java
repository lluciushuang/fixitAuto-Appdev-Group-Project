package model.dao;
import model.DatabaseConnection;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class ServiceCategoryDAO {
    public Map<String, String> getAllCategoriesAsMap() {
        Map<String, String> categories = new LinkedHashMap<>();
        String sql = "SELECT category_id, name FROM service_categories WHERE status = 'active' ORDER BY name";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                categories.put(rs.getString("category_id"), rs.getString("name"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return categories;
    }
}