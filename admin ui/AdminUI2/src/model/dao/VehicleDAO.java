package model.dao;

import model.DatabaseConnection;
import model.Vehicle; // Pastikan Anda sudah membuat POJO Vehicle

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class VehicleDAO {

    public List<Vehicle> getAllActiveVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT v.vehicle_id, v.plate_number, c.name as customer_name, v.brand, v.model, v.year " +
                "FROM vehicles v JOIN customers c ON v.customer_id = c.customer_id " +
                "WHERE v.status = 'active' ORDER BY v.vehicle_id";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Vehicle vehicle = new Vehicle();
                vehicle.setVehicleId(rs.getString("vehicle_id"));
                vehicle.setPlateNumber(rs.getString("plate_number"));
                vehicle.setCustomerName(rs.getString("customer_name"));
                vehicle.setBrand(rs.getString("brand"));
                vehicle.setModel(rs.getString("model"));
                vehicle.setYear(rs.getInt("year"));
                vehicles.add(vehicle);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vehicles;
    }

    public List<Vehicle> searchVehiclesByPlate(String plateNumber) {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT v.vehicle_id, v.plate_number, c.name as customer_name, v.brand, v.model, v.year " +
                "FROM vehicles v JOIN customers c ON v.customer_id = c.customer_id " +
                "WHERE v.status = 'active' AND v.plate_number LIKE ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + plateNumber + "%");
            try(ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    Vehicle vehicle = new Vehicle();
                    vehicle.setVehicleId(rs.getString("vehicle_id"));
                    vehicle.setPlateNumber(rs.getString("plate_number"));
                    vehicle.setCustomerName(rs.getString("customer_name"));
                    vehicle.setBrand(rs.getString("brand"));
                    vehicle.setModel(rs.getString("model"));
                    vehicle.setYear(rs.getInt("year"));
                    vehicles.add(vehicle);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vehicles;
    }

    public Vehicle getVehicleById(String vehicleId) {
        Vehicle vehicle = null;
        String sql = "SELECT * FROM vehicles WHERE vehicle_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vehicleId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    vehicle = new Vehicle();
                    vehicle.setVehicleId(rs.getString("vehicle_id"));
                    vehicle.setCustomerId(rs.getString("customer_id"));
                    vehicle.setPlateNumber(rs.getString("plate_number"));
                    vehicle.setBrand(rs.getString("brand"));
                    vehicle.setModel(rs.getString("model"));
                    vehicle.setYear(rs.getInt("year"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vehicle;
    }

    public void addVehicle(Vehicle vehicle) {
        String sql = "INSERT INTO vehicles (vehicle_id, customer_id, plate_number, brand, model, year, status) VALUES (?, ?, ?, ?, ?, ?, 'active')";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vehicle.getVehicleId());
            pstmt.setString(2, vehicle.getCustomerId());
            pstmt.setString(3, vehicle.getPlateNumber());
            pstmt.setString(4, vehicle.getBrand());
            pstmt.setString(5, vehicle.getModel());
            pstmt.setInt(6, vehicle.getYear());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateVehicle(Vehicle vehicle) {
        String sql = "UPDATE vehicles SET customer_id = ?, plate_number = ?, brand = ?, model = ?, year = ? WHERE vehicle_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vehicle.getCustomerId());
            pstmt.setString(2, vehicle.getPlateNumber());
            pstmt.setString(3, vehicle.getBrand());
            pstmt.setString(4, vehicle.getModel());
            pstmt.setInt(5, vehicle.getYear());
            pstmt.setString(6, vehicle.getVehicleId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteVehicle(String vehicleId) {
        String sql = "UPDATE vehicles SET status = 'deleted' WHERE vehicle_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vehicleId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Tambahkan metode ini di dalam kelas VehicleDAO
    public Map<String, String> getVehiclesByCustomerIdAsMap(String customerId) {
        Map<String, String> vehiclesMap = new java.util.LinkedHashMap<>();
        String sql = "SELECT vehicle_id, plate_number FROM vehicles WHERE status = 'active' AND customer_id = ? ORDER BY plate_number";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    vehiclesMap.put(rs.getString("vehicle_id"), rs.getString("plate_number"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vehiclesMap;
    }


    public String generateNextId() {
        String prefix = "VEH-";
        int nextNumber = 1;
        String sql = "SELECT COUNT(*) AS total_rows FROM vehicles";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) nextNumber = rs.getInt("total_rows") + 1;
        } catch (SQLException e) { e.printStackTrace(); }
        return String.format("%s%03d", prefix, nextNumber);
    }
}