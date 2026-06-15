package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DataAccessObject {
    private final Connection conn = DatabaseConnector.getConnection();

    public User authenticateUser(String username, String password) {
        String sql = "SELECT user_id, full_name, username, role, customer_id FROM users WHERE username = ? AND password_hash = ? AND status = 'active' AND role = 'Customer' AND customer_id IS NOT NULL";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String customerId = rs.getString("customer_id");
                if (customerId == null || customerId.trim().isEmpty()) return null;
                return new User(rs.getString("user_id"), rs.getString("full_name"), rs.getString("username"), rs.getString("role"), customerId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Customer getCustomerById(String customerId) {
        String sql = "SELECT * FROM customers WHERE customer_id = ? AND status = 'active'";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Customer(rs.getString("customer_id"), rs.getString("name"), rs.getString("phone"), rs.getString("email"), rs.getString("type"), rs.getString("price_level_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateCustomerProfile(String customerId, String newEmail, String newPhone) {
        String sql = "UPDATE customers SET email = ?, phone = ? WHERE customer_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newEmail);
            stmt.setString(2, newPhone);
            stmt.setString(3, customerId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Vehicle> getVehiclesByCustomerId(String customerId) {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE customer_id = ? AND status = 'active'";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                vehicles.add(new Vehicle(rs.getString("vehicle_id"), rs.getString("customer_id"), rs.getString("plate_number"), rs.getString("brand"), rs.getString("model"), rs.getInt("year")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vehicles;
    }

    public boolean addVehicle(Vehicle vehicle) {
        String vehicleId = "VEH-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String sql = "INSERT INTO vehicles (vehicle_id, customer_id, plate_number, brand, model, year, status) VALUES (?, ?, ?, ?, ?, ?, 'active')";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, vehicleId);
            stmt.setString(2, vehicle.customerId);
            stmt.setString(3, vehicle.plateNumber);
            stmt.setString(4, vehicle.brand);
            stmt.setString(5, vehicle.model);
            stmt.setInt(6, vehicle.year);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<WorkOrder> getWorkOrdersByCustomerId(String customerId) {
        List<WorkOrder> workOrders = new ArrayList<>();
        String sql = "SELECT wo.*, v.plate_number FROM work_orders wo JOIN vehicles v ON wo.vehicle_id = v.vehicle_id WHERE wo.customer_id = ? AND wo.status != 'deleted' ORDER BY wo.order_date DESC";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                workOrders.add(new WorkOrder(
                        rs.getString("work_order_id"),
                        rs.getString("vehicle_id"),
                        rs.getString("plate_number"),
                        rs.getString("order_date"),
                        rs.getString("customer_complaint"),
                        rs.getDouble("total_amount"),
                        rs.getString("status")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return workOrders;
    }

    public List<WorkOrderItem> getDetailsByWorkOrderId(String workOrderId) {
        List<WorkOrderItem> items = new ArrayList<>();
        String servicesSql = "SELECT s.service_id, s.name, wos.price FROM work_order_services wos JOIN services s ON wos.service_id = s.service_id WHERE wos.work_order_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(servicesSql)) {
            stmt.setString(1, workOrderId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                items.add(new WorkOrderItem(rs.getString("service_id"), "Jasa: " + rs.getString("name"), "service", 1, rs.getDouble("price")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String partsSql = "SELECT p.part_id, p.part_name, wop.quantity, wop.price FROM work_order_parts wop JOIN parts p ON wop.part_id = p.part_id WHERE wop.work_order_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(partsSql)) {
            stmt.setString(1, workOrderId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                items.add(new WorkOrderItem(rs.getString("part_id"), rs.getString("part_name"), "part", rs.getInt("quantity"), rs.getDouble("price")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    public List<Service> getServicesByCategoryId(String categoryId) {
        List<Service> services = new ArrayList<>();
        String sql = "SELECT service_id, name, base_price FROM services WHERE category_id = ? AND status = 'active'";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, categoryId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                services.add(new Service(rs.getString("service_id"), rs.getString("name"), rs.getDouble("base_price")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return services;
    }

    public List<Part> getPartsByCategoryId(String categoryId) {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT part_id, part_name, price, stock FROM parts WHERE category_id = ? AND status = 'active' AND stock > 0";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, categoryId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                parts.add(new Part(rs.getString("part_id"), rs.getString("part_name"), rs.getDouble("price"), rs.getInt("stock")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return parts;
    }

    public <T> List<T> getCategories(String tableName, Class<T> type) {
        List<T> categories = new ArrayList<>();
        String sql = "SELECT category_id, name FROM " + tableName + " WHERE status = 'active'";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                if (type == Service.class) {
                    categories.add(type.cast(new Service(rs.getString("category_id"), rs.getString("name"), 0)));
                } else if (type == Part.class) {
                    categories.add(type.cast(new Part(rs.getString("category_id"), rs.getString("name"), 0, 0)));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return categories;
    }

    public Technician findAvailableTechnician() {
        String sql = "SELECT technician_id, name FROM technicians WHERE status = 'active' AND technician_id NOT IN (SELECT DISTINCT technician_id FROM work_orders WHERE status IN ('pending', 'in_progress')) ORDER BY RAND() LIMIT 1";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return new Technician(rs.getString("technician_id"), rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean cancelWorkOrder(String workOrderId) {
        String sql = "UPDATE work_orders SET status = 'deleted' WHERE work_order_id = ? AND status = 'pending'";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, workOrderId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean createWorkOrderFromBooking(WorkOrder newWorkOrder, List<WorkOrderItem> items, String customerId, String vehicleId, String technicianId) {
        String woSql = "INSERT INTO work_orders (work_order_id, customer_id, vehicle_id, technician_id, order_date, customer_complaint, total_amount, status) VALUES (?, ?, ?, ?, NOW(), ?, ?, 'pending')";
        String wosSql = "INSERT INTO work_order_services (work_order_id, service_id, price) VALUES (?, ?, ?)";
        String wopSql = "INSERT INTO work_order_parts (work_order_id, part_id, quantity, price) VALUES (?, ?, ?, ?)";

        Connection connection = null;
        try {
            connection = DatabaseConnector.getConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement woStmt = connection.prepareStatement(woSql)) {
                woStmt.setString(1, newWorkOrder.id);
                woStmt.setString(2, customerId);
                woStmt.setString(3, vehicleId);
                woStmt.setString(4, technicianId);
                woStmt.setString(5, newWorkOrder.complaint);
                woStmt.setDouble(6, newWorkOrder.totalAmount);
                woStmt.executeUpdate();
            }

            try (PreparedStatement wosStmt = connection.prepareStatement(wosSql)) {
                for (WorkOrderItem item : items) {
                    if ("service".equals(item.type)) {
                        wosStmt.setString(1, newWorkOrder.id);
                        wosStmt.setString(2, item.id);
                        wosStmt.setDouble(3, item.price);
                        wosStmt.addBatch();
                    }
                }
                wosStmt.executeBatch();
            }

            try (PreparedStatement wopStmt = connection.prepareStatement(wopSql)) {
                for (WorkOrderItem item : items) {
                    if ("part".equals(item.type)) {
                        wopStmt.setString(1, newWorkOrder.id);
                        wopStmt.setString(2, item.id);
                        wopStmt.setInt(3, item.quantity);
                        wopStmt.setDouble(4, item.price);
                        wopStmt.addBatch();
                    }
                }
                wopStmt.executeBatch();
            }

            connection.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            if (connection != null) {
                try {
                    System.err.println("Transaksi gagal, melakukan rollback.");
                    connection.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public boolean updateWorkOrder(String workOrderId, String complaint, double totalAmount, List<WorkOrderItem> items) {
        String updateWoSql = "UPDATE work_orders SET customer_complaint = ?, total_amount = ? WHERE work_order_id = ? AND status = 'pending'";
        String deleteServicesSql = "DELETE FROM work_order_services WHERE work_order_id = ?";
        String deletePartsSql = "DELETE FROM work_order_parts WHERE work_order_id = ?";
        String insertServiceSql = "INSERT INTO work_order_services (work_order_id, service_id, price) VALUES (?, ?, ?)";
        String insertPartSql = "INSERT INTO work_order_parts (work_order_id, part_id, quantity, price) VALUES (?, ?, ?, ?)";

        Connection connection = null;
        try {
            connection = DatabaseConnector.getConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement stmt = connection.prepareStatement(deleteServicesSql)) {
                stmt.setString(1, workOrderId);
                stmt.executeUpdate();
            }
            try (PreparedStatement stmt = connection.prepareStatement(deletePartsSql)) {
                stmt.setString(1, workOrderId);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = connection.prepareStatement(insertServiceSql)) {
                for (WorkOrderItem item : items) {
                    if ("service".equals(item.type)) {
                        stmt.setString(1, workOrderId);
                        stmt.setString(2, item.id);
                        stmt.setDouble(3, item.price);
                        stmt.addBatch();
                    }
                }
                stmt.executeBatch();
            }

            try (PreparedStatement stmt = connection.prepareStatement(insertPartSql)) {
                for (WorkOrderItem item : items) {
                    if ("part".equals(item.type)) {
                        stmt.setString(1, workOrderId);
                        stmt.setString(2, item.id);
                        stmt.setInt(3, item.quantity);
                        stmt.setDouble(4, item.price);
                        stmt.addBatch();
                    }
                }
                stmt.executeBatch();
            }

            try (PreparedStatement stmt = connection.prepareStatement(updateWoSql)) {
                stmt.setString(1, complaint);
                stmt.setDouble(2, totalAmount);
                stmt.setString(3, workOrderId);
                stmt.executeUpdate();
            }

            connection.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public List<Vehicle> getVehiclesNeedingService(String customerId) {
        List<Vehicle> vehiclesToService = new ArrayList<>();
        String sql = "SELECT v.* FROM vehicles v " +
                "LEFT JOIN work_orders wo ON v.vehicle_id = wo.vehicle_id " +
                "WHERE v.customer_id = ? AND v.status = 'active' " +
                "GROUP BY v.vehicle_id " +
                "HAVING MAX(wo.order_date) <= DATE_SUB(CURDATE(), INTERVAL 6 MONTH) OR MAX(wo.order_date) IS NULL";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                vehiclesToService.add(new Vehicle(
                        rs.getString("vehicle_id"), rs.getString("customer_id"), rs.getString("plate_number"),
                        rs.getString("brand"), rs.getString("model"), rs.getInt("year")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vehiclesToService;
    }

    public WorkOrder getLatestCompletedWorkOrder(String customerId) {
        String sql = "SELECT wo.*, v.plate_number FROM work_orders wo JOIN vehicles v ON wo.vehicle_id = v.vehicle_id " +
                "WHERE wo.customer_id = ? AND wo.status = 'completed' " +
                "ORDER BY wo.order_date DESC LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new WorkOrder(
                        rs.getString("work_order_id"), rs.getString("vehicle_id"), rs.getString("plate_number"), rs.getString("order_date"),
                        rs.getString("customer_complaint"), rs.getDouble("total_amount"), rs.getString("status")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean registerNewCustomer(String fullName, String username, String password, String email, String phone) {
        // PERBAIKAN: Memperpendek ID agar sesuai dengan batas varchar(10)
        String customerId = "CUST-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase(); // Total 9 karakter
        String userId = "USR-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase(); // Total 9 karakter

        String insertCustomerSql = "INSERT INTO customers (customer_id, name, phone, email, type, price_level_id, status) VALUES (?, ?, ?, ?, 'Individual', 'PL-ECER', 'active')";
        String insertUserSql = "INSERT INTO users (user_id, full_name, username, password_hash, role, customer_id, status) VALUES (?, ?, ?, ?, 'Customer', ?, 'active')";

        Connection connection = null;
        try {
            connection = DatabaseConnector.getConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement stmt = connection.prepareStatement(insertCustomerSql)) {
                stmt.setString(1, customerId);
                stmt.setString(2, fullName);
                stmt.setString(3, phone);
                stmt.setString(4, email);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = connection.prepareStatement(insertUserSql)) {
                stmt.setString(1, userId);
                stmt.setString(2, fullName);
                stmt.setString(3, username);
                stmt.setString(4, password); // Di dunia nyata, ini harus di-hash!
                stmt.setString(5, customerId);
                stmt.executeUpdate();
            }

            connection.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            if (connection != null) {
                try {
                    System.err.println("Transaksi pendaftaran gagal, melakukan rollback.");
                    connection.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}