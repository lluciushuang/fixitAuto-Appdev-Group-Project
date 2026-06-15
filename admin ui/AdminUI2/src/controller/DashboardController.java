package controller;

import model.dao.PartDAO;
import model.dao.WorkOrderDAO;
import model.Part;
import model.WorkOrder;
import view.components.DashboardView;
import view.MainFrame;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.swing.Timer;

public class DashboardController {
    private final DashboardView view;
    private final WorkOrderDAO workOrderDAO;
    private final PartDAO partDAO;
    private Timer refreshTimer;

    public DashboardController(MainFrame mainFrame) {
        this.view = mainFrame.getDashboardView();
        this.workOrderDAO = new WorkOrderDAO();
        this.partDAO = new PartDAO();

        if (this.view != null) {
            updateDashboard();
            startAutoRefresh();
        }
    }


    private void startAutoRefresh() {
        int delay = 5 * 1000;

        refreshTimer = new Timer(delay, e -> {
            System.out.println("Auto-refreshing dashboard...");
            updateDashboard();
        });

        refreshTimer.setInitialDelay(0);
        refreshTimer.start();
    }


    public void stopAutoRefresh() {
        if (refreshTimer != null && refreshTimer.isRunning()) {
            refreshTimer.stop();
            System.out.println("Dashboard auto-refresh stopped."); // Opsional: log
        }
    }

    public void updateDashboard() {
        List<WorkOrder> allWorkOrders = workOrderDAO.getWorkOrders("", "All");
        List<Part> lowStockParts = partDAO.getLowStockParts(10);

        long ongoingCount = allWorkOrders.stream()
                .filter(wo -> "in_progress".equalsIgnoreCase(wo.getStatus()))
                .count();

        long newOrdersTodayCount = allWorkOrders.stream()
                .filter(wo -> wo.getOrderDate().toLocalDateTime().toLocalDate().equals(java.time.LocalDate.now()))
                .count();

        view.updateOngoingJobs(String.valueOf(ongoingCount));
        view.updateNewOrders(String.valueOf(newOrdersTodayCount));
        view.updateLowStock(String.valueOf(lowStockParts.size()));

        BigDecimal totalRevenueToday = workOrderDAO.getTodaysRevenue();
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        view.updateDailyRevenue(currencyFormat.format(totalRevenueToday));

        List<WorkOrder> ongoingWorkOrders = allWorkOrders.stream()
                .filter(wo -> "in_progress".equalsIgnoreCase(wo.getStatus()))
                .collect(Collectors.toList());

        Object[][] ongoingData = new Object[ongoingWorkOrders.size()][4];
        for (int i = 0; i < ongoingWorkOrders.size(); i++) {
            WorkOrder wo = ongoingWorkOrders.get(i);
            ongoingData[i][0] = wo.getWorkOrderId();
            ongoingData[i][1] = wo.getCustomerName();
            ongoingData[i][2] = wo.getPlateNumber();
            ongoingData[i][3] = wo.getTechnicianName();
        }
        view.setOngoingJobsTableData(ongoingData);

        Object[][] lowStockData = new Object[lowStockParts.size()][3];
        for (int i = 0; i < lowStockParts.size(); i++) {
            Part p = lowStockParts.get(i);
            lowStockData[i][0] = p.getPartId();
            lowStockData[i][1] = p.getPartName();
            lowStockData[i][2] = p.getStock();
        }
        view.setLowStockTableData(lowStockData);
    }
}