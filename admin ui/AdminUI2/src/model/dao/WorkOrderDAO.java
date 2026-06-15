package model.dao;

import model.DatabaseConnection;
import model.WorkOrder;
import model.WorkOrderItem;

import java.math.BigDecimal;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WorkOrderDAO {

    private final PartDAO partDAO = new PartDAO();

    public List<WorkOrder> getWorkOrders(String searchTerm, String statusFilter) {
        List<WorkOrder> workOrders = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT wo.work_order_id, wo.order_date, c.name AS customer_name, v.plate_number, " +
                        "t.name AS technician_name, wo.status, wo.total_amount, wo.last_edited FROM work_orders wo " +
                        "JOIN customers c ON wo.customer_id = c.customer_id " +
                        "JOIN vehicles v ON wo.vehicle_id = v.vehicle_id " +
                        "JOIN technicians t ON wo.technician_id = t.technician_id " +
                        "WHERE wo.status <> 'deleted'"
        );

        if (!"All".equalsIgnoreCase(statusFilter)) { sql.append(" AND wo.status = ?"); }
        if (searchTerm != null && !searchTerm.trim().isEmpty()) { sql.append(" AND c.name LIKE ?"); }
        sql.append(" ORDER BY wo.order_date DESC");

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            if (!"All".equalsIgnoreCase(statusFilter)) { pstmt.setString(paramIndex++, statusFilter); }
            if (searchTerm != null && !searchTerm.trim().isEmpty()) { pstmt.setString(paramIndex++, "%" + searchTerm + "%"); }

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    WorkOrder wo = new WorkOrder();
                    wo.setWorkOrderId(rs.getString("work_order_id"));
                    wo.setOrderDate(rs.getTimestamp("order_date"));
                    wo.setCustomerName(rs.getString("customer_name"));
                    wo.setPlateNumber(rs.getString("plate_number"));
                    wo.setTechnicianName(rs.getString("technician_name"));
                    wo.setStatus(rs.getString("status"));
                    wo.setTotalAmount(rs.getBigDecimal("total_amount"));
                    wo.setLastEdited(rs.getTimestamp("last_edited"));
                    workOrders.add(wo);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return workOrders;
    }

    public WorkOrder getWorkOrderById(String workOrderId) {
        WorkOrder wo = null;
        String sql = "SELECT * FROM work_orders WHERE work_order_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, workOrderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    wo = new WorkOrder();
                    wo.setWorkOrderId(rs.getString("work_order_id"));
                    wo.setCustomerId(rs.getString("customer_id"));
                    wo.setVehicleId(rs.getString("vehicle_id"));
                    wo.setTechnicianId(rs.getString("technician_id"));
                    wo.setCustomerComplaint(rs.getString("customer_complaint"));
                    wo.setOrderDate(rs.getTimestamp("order_date"));
                    wo.setStatus(rs.getString("status"));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return wo;
    }

    public void addWorkOrder(WorkOrder wo) {
        String sql = "INSERT INTO work_orders (work_order_id, customer_id, vehicle_id, technician_id, customer_complaint, order_date, status) " +
                "VALUES (?, ?, ?, ?, ?, NOW(), 'pending')";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, wo.getWorkOrderId());
            pstmt.setString(2, wo.getCustomerId());
            pstmt.setString(3, wo.getVehicleId());
            pstmt.setString(4, wo.getTechnicianId());
            pstmt.setString(5, wo.getCustomerComplaint());
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updateWorkOrder(WorkOrder wo) {
        String sql = "UPDATE work_orders SET customer_id = ?, vehicle_id = ?, technician_id = ?, customer_complaint = ?, status = ? WHERE work_order_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, wo.getCustomerId());
            pstmt.setString(2, wo.getVehicleId());
            pstmt.setString(3, wo.getTechnicianId());
            pstmt.setString(4, wo.getCustomerComplaint());
            pstmt.setString(5, wo.getStatus());
            pstmt.setString(6, wo.getWorkOrderId());
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }


    public boolean deleteWorkOrderAndReturnStock(String workOrderId) {

        List<WorkOrderItem> originalParts = getPartsForWorkOrder(workOrderId);
        Connection conn = DatabaseConnection.getConnection();

        try {
            conn.setAutoCommit(false);

            for (WorkOrderItem item : originalParts) {
                partDAO.updateStock(conn, item.getItemId(), item.getQuantity());
            }

            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM work_order_services WHERE work_order_id = ?")) {
                pstmt.setString(1, workOrderId);
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM work_order_parts WHERE work_order_id = ?")) {
                pstmt.setString(1, workOrderId);
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmt = conn.prepareStatement("UPDATE work_orders SET status = 'deleted' WHERE work_order_id = ?")) {
                pstmt.setString(1, workOrderId);
                pstmt.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public List<WorkOrderItem> getServicesForWorkOrder(String workOrderId) {
        List<WorkOrderItem> items = new ArrayList<>();
        String sql = "SELECT wos.service_id, s.name, wos.price " +
                "FROM work_order_services wos JOIN services s ON wos.service_id = s.service_id " +
                "WHERE wos.work_order_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, workOrderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new WorkOrderItem(
                            rs.getString("service_id"),
                            rs.getString("name"),
                            1,
                            rs.getBigDecimal("price"),
                            true
                    ));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return items;
    }


    public List<WorkOrderItem> getPartsForWorkOrder(String workOrderId) {
        List<WorkOrderItem> items = new ArrayList<>();
        String sql = "SELECT wop.part_id, p.part_name, wop.quantity, wop.price " +
                "FROM work_order_parts wop JOIN parts p ON wop.part_id = p.part_id " +
                "WHERE wop.work_order_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, workOrderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new WorkOrderItem(
                            rs.getString("part_id"),
                            rs.getString("part_name"),
                            rs.getInt("quantity"),
                            rs.getBigDecimal("price"),
                            false
                    ));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return items;
    }

    public BigDecimal getTodaysRevenue() {

        BigDecimal totalRevenue = BigDecimal.ZERO;
        String sql = "SELECT SUM(total_amount) AS todays_revenue FROM work_orders " +
                "WHERE status = 'completed' AND DATE(last_edited) = CURDATE()";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                BigDecimal result = rs.getBigDecimal("todays_revenue");
                if (result != null) {
                    totalRevenue = result;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return totalRevenue;
    }

    public boolean saveWorkOrderDetails(WorkOrder wo, List<WorkOrderItem> newItems, List<WorkOrderItem> originalItems, boolean isNew) {
        Connection conn = DatabaseConnection.getConnection();
        try {
            conn.setAutoCommit(false);

            if (isNew) {
                String sql = "INSERT INTO work_orders (work_order_id, customer_id, vehicle_id, technician_id, customer_complaint, order_date, status, total_amount) " +
                        "VALUES (?, ?, ?, ?, ?, NOW(), ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, wo.getWorkOrderId());
                    pstmt.setString(2, wo.getCustomerId());
                    pstmt.setString(3, wo.getVehicleId());
                    pstmt.setString(4, wo.getTechnicianId());
                    pstmt.setString(5, wo.getCustomerComplaint());
                    pstmt.setString(6, wo.getStatus());
                    pstmt.setBigDecimal(7, wo.getTotalAmount());
                    pstmt.executeUpdate();
                }
            } else {
                String sql = "UPDATE work_orders SET customer_id = ?, vehicle_id = ?, technician_id = ?, " +
                        "customer_complaint = ?, status = ?, total_amount = ?, last_edited = NOW() " +
                        "WHERE work_order_id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, wo.getCustomerId());
                    pstmt.setString(2, wo.getVehicleId());
                    pstmt.setString(3, wo.getTechnicianId());
                    pstmt.setString(4, wo.getCustomerComplaint());
                    pstmt.setString(5, wo.getStatus());
                    pstmt.setBigDecimal(6, wo.getTotalAmount());
                    pstmt.setString(7, wo.getWorkOrderId()); // Parameter work_order_id sekarang di index ke-7
                    pstmt.executeUpdate();
                }
            }

            calculateAndApplyStockChanges(conn, originalItems, newItems);


            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM work_order_services WHERE work_order_id = ?")) {
                pstmt.setString(1, wo.getWorkOrderId());
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM work_order_parts WHERE work_order_id = ?")) {
                pstmt.setString(1, wo.getWorkOrderId());
                pstmt.executeUpdate();
            }

            // 4. Masukkan semua detail baru
            String sqlServices = "INSERT INTO work_order_services (work_order_id, service_id, price) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlServices)) {
                for (WorkOrderItem item : newItems) {
                    if (item.isService()) {
                        pstmt.setString(1, wo.getWorkOrderId());
                        pstmt.setString(2, item.getItemId());
                        pstmt.setBigDecimal(3, item.getPrice());
                        pstmt.addBatch();
                    }
                }
                pstmt.executeBatch();
            }

            String sqlParts = "INSERT INTO work_order_parts (work_order_id, part_id, quantity, price) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlParts)) {
                for (WorkOrderItem item : newItems) {
                    if (!item.isService()) {
                        pstmt.setString(1, wo.getWorkOrderId());
                        pstmt.setString(2, item.getItemId());
                        pstmt.setInt(3, item.getQuantity());
                        pstmt.setBigDecimal(4, item.getPrice());
                        pstmt.addBatch();
                    }
                }
                pstmt.executeBatch();
            }

            conn.commit(); // Selesaikan transaksi jika semua berhasil
            return true;

        } catch (SQLException e) {
            try {
                conn.rollback(); // Batalkan semua perubahan jika ada error
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                conn.setAutoCommit(true); // Kembalikan ke mode normal
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void calculateAndApplyStockChanges(Connection conn, List<WorkOrderItem> originalItems, List<WorkOrderItem> newItems) throws SQLException {
        Map<String, Integer> originalStockMap = new HashMap<>();
        for (WorkOrderItem item : originalItems) {
            if (!item.isService()) originalStockMap.put(item.getItemId(), item.getQuantity());
        }

        Map<String, Integer> newStockMap = new HashMap<>();
        for (WorkOrderItem item : newItems) {
            if (!item.isService()) newStockMap.put(item.getItemId(), newStockMap.getOrDefault(item.getItemId(), 0) + item.getQuantity());
        }

        Map<String, Integer> stockChanges = new HashMap<>();
        // Gabungkan semua ID part dari list lama dan baru
        newStockMap.keySet().forEach(partId -> stockChanges.put(partId, 0));
        originalStockMap.keySet().forEach(partId -> stockChanges.put(partId, 0));

        // Hitung perubahannya
        for (String partId : stockChanges.keySet()) {
            int originalQty = originalStockMap.getOrDefault(partId, 0);
            int newQty = newStockMap.getOrDefault(partId, 0);
            int change = originalQty - newQty; // Positif jika stok kembali, negatif jika stok berkurang
            if (change != 0) {
                partDAO.updateStock(conn, partId, change);
            }
        }
    }


}