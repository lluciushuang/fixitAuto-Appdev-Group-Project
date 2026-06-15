package controller;

import model.*;
import view.AddVehicleDialog;
import view.DashboardView;
import view.EditWorkOrderDialog;
import view.LoginView;
import view.NotificationService;
import view.ActionPanelEditor;
import view.ActionPanelRenderer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class DashboardController {
    private final DashboardView view;
    private final DataAccessObject model;
    private final Customer currentCustomer;
    private List<WorkOrderItem> currentBookingItems = new ArrayList<>();
    private Timer refreshTimer; 
    private String lastNotifiedCompletedWO_ID = null; 

    public DashboardController(DashboardView view, DataAccessObject model, Customer customer) {
        this.view = view;
        this.model = model;
        this.currentCustomer = customer;
        initController();
        loadInitialData();
        startAutoRefresh(); 
    }

    private void initController() {
        view.addSidebarButtonListener(new SidebarActionListener());
        view.addProfileEditListener(e -> handleEditProfile());
        view.addProfileSaveListener(e -> handleSaveProfile());
        view.addProfileCancelListener(e -> handleCancelEditProfile());

        view.getHistoryTable().getColumnModel().getColumn(4).setCellRenderer(new ActionPanelRenderer());
        view.getHistoryTable().getColumnModel().getColumn(4).setCellEditor(new ActionPanelEditor(this));

        view.addAddVehicleListener(e -> handleAddVehicle());

        view.addTestReminderNotificationListener(e -> handleTestReminderNotification());
        view.addTestCompletionNotificationListener(e -> handleTestCompletionNotification());

        view.getBookingServiceCategoryComboBox().addItemListener(e -> { if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) loadServicesForCategory(); });
        view.getBookingPartCategoryComboBox().addItemListener(e -> { if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) loadPartsForCategory(); });
        view.getBookingAddServiceButton().addActionListener(e -> addServiceToBooking());
        view.getBookingAddPartButton().addActionListener(e -> addPartToBooking());
        view.getBookingClearButton().addActionListener(e -> clearBooking());
        view.getBookingSubmitButton().addActionListener(e -> submitBooking());
    }

    private void startAutoRefresh() {
        refreshTimer = new Timer(5000, e -> {
            loadAndDisplayHistory();
            loadAndDisplayVehicles();
            checkAndNotifyForCompletion();
        });
        refreshTimer.setInitialDelay(5000);
        refreshTimer.start();
    }

    private void loadInitialData() {
        view.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<Void, Void>() {
            List<Vehicle> vehicles;
            List<WorkOrder> workOrders;
            List<Service> serviceCategories;
            List<Part> partCategories;

            @Override
            protected Void doInBackground() throws Exception {
                vehicles = model.getVehiclesByCustomerId(currentCustomer.id);
                workOrders = model.getWorkOrdersByCustomerId(currentCustomer.id);
                serviceCategories = model.getCategories("service_categories", Service.class);
                partCategories = model.getCategories("part_categories", Part.class);

                WorkOrder lastCompleted = model.getLatestCompletedWorkOrder(currentCustomer.id);
                if(lastCompleted != null) {
                    lastNotifiedCompletedWO_ID = lastCompleted.id;
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    view.updateDashboardData(vehicles.size(), workOrders.size());
                    view.displayVehicles(vehicles);
                    view.displayHistory(workOrders);
                    view.displayProfile(currentCustomer);

                    JComboBox<Vehicle> vCombo = view.getBookingVehicleComboBox();
                    vCombo.removeAllItems();
                    vCombo.addItem(new Vehicle(null,null,"- Pilih Kendaraan -", "", "", 0));
                    vehicles.forEach(vCombo::addItem);

                    JComboBox<Service> scCombo = view.getBookingServiceCategoryComboBox();
                    scCombo.removeAllItems();
                    scCombo.addItem(new Service(null, "- Pilih Kategori Jasa -", 0));
                    serviceCategories.forEach(scCombo::addItem);

                    JComboBox<Part> pcCombo = view.getBookingPartCategoryComboBox();
                    pcCombo.removeAllItems();
                    pcCombo.addItem(new Part(null, "- Pilih Kategori Part -", 0, 0));
                    partCategories.forEach(pcCombo::addItem);

                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    view.setCursor(Cursor.getDefaultCursor());
                }
            }
        }.execute();
    }

    private void checkAndNotifyForCompletion() {
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                WorkOrder latestCompletedWO = model.getLatestCompletedWorkOrder(currentCustomer.id);
                if (latestCompletedWO != null && !latestCompletedWO.id.equals(lastNotifiedCompletedWO_ID)) {
                    List<WorkOrderItem> items = model.getDetailsByWorkOrderId(latestCompletedWO.id);
                    return new Object[]{latestCompletedWO, items};
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    Object[] result = get();
                    if (result != null) {
                        WorkOrder completedWO = (WorkOrder) result[0];
                        List<WorkOrderItem> items = (List<WorkOrderItem>) result[1];


                        NotificationService.showWorkOrderCompleteNotification(completedWO, items, view);


                        lastNotifiedCompletedWO_ID = completedWO.id;
                    }
                } catch (Exception e) {

                    e.printStackTrace();
                }
            }
        }.execute();
    }


    private void handleTestReminderNotification() {
        view.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<List<Vehicle>, Void>() {
            @Override
            protected List<Vehicle> doInBackground() {
                return model.getVehiclesNeedingService(currentCustomer.id);
            }
            @Override
            protected void done() {
                try {
                    List<Vehicle> vehiclesToService = get();
                    if (vehiclesToService != null && !vehiclesToService.isEmpty()) {
                        NotificationService.showServiceReminderNotification(vehiclesToService, view);
                    } else {
                        JOptionPane.showMessageDialog(view,
                                "Tidak ada kendaraan yang memerlukan servis saat ini (terakhir servis < 6 bulan).\n" +
                                        "Pastikan tanggal di database sudah lewat 6 bulan untuk memicu notifikasi.",
                                "Info Notifikasi", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    view.setCursor(Cursor.getDefaultCursor());
                }
            }
        }.execute();
    }

    private void handleTestCompletionNotification() {
        view.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                WorkOrder latestCompletedWO = model.getLatestCompletedWorkOrder(currentCustomer.id);
                if (latestCompletedWO != null) {
                    List<WorkOrderItem> items = model.getDetailsByWorkOrderId(latestCompletedWO.id);
                    return new Object[]{latestCompletedWO, items};
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    Object[] result = get();
                    if (result != null) {
                        WorkOrder completedWO = (WorkOrder) result[0];
                        List<WorkOrderItem> items = (List<WorkOrderItem>) result[1];
                        NotificationService.showWorkOrderCompleteNotification(completedWO, items, view);
                    } else {
                        JOptionPane.showMessageDialog(view,
                                "Tidak ditemukan work order dengan status 'completed' untuk pelanggan ini.",
                                "Info Notifikasi", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    view.setCursor(Cursor.getDefaultCursor());
                }
            }
        }.execute();
    }

    public void handleCancelWorkOrder(String workOrderId) {
        int response = JOptionPane.showConfirmDialog(view,
                "Apakah Anda yakin ingin membatalkan booking ini?\nTindakan ini tidak dapat diurungkan.",
                "Konfirmasi Pembatalan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (response == JOptionPane.YES_OPTION) {
            view.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return model.cancelWorkOrder(workOrderId);
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(view, "Booking berhasil dibatalkan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                            loadAndDisplayHistory();
                        } else {
                            JOptionPane.showMessageDialog(view, "Gagal membatalkan booking.\nKemungkinan booking sudah diproses oleh bengkel.", "Gagal", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        view.setCursor(Cursor.getDefaultCursor());
                    }
                }
            }.execute();
        }
    }

    public void handleEditWorkOrder(WorkOrder wo) {
        view.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<List<WorkOrderItem>, Void>() {
            @Override
            protected List<WorkOrderItem> doInBackground() {
                return model.getDetailsByWorkOrderId(wo.id);
            }

            @Override
            protected void done() {
                try {
                    List<WorkOrderItem> items = get();
                    EditWorkOrderDialog dialog = new EditWorkOrderDialog(view, wo, items, model);
                    view.setCursor(Cursor.getDefaultCursor());
                    dialog.setVisible(true);

                    if (dialog.isSaved()) {
                        updateWorkOrderInDatabase(wo.id, dialog.getComplaint(), dialog.getTotalAmount(), dialog.getUpdatedItems());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    view.setCursor(Cursor.getDefaultCursor());
                }
            }
        }.execute();
    }

    private void updateWorkOrderInDatabase(String workOrderId, String complaint, double totalAmount, List<WorkOrderItem> items) {
        view.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return model.updateWorkOrder(workOrderId, complaint, totalAmount, items);
            }
            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(view, "Work order berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                        loadAndDisplayHistory();
                    } else {
                        JOptionPane.showMessageDialog(view, "Gagal memperbarui work order.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    view.setCursor(Cursor.getDefaultCursor());
                }
            }
        }.execute();
    }

    private void handleAddVehicle() {
        AddVehicleDialog dialog = new AddVehicleDialog(view);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            Vehicle newVehicle = new Vehicle(null, currentCustomer.id, dialog.getPlateNumber(), dialog.getBrand(), dialog.getModel(), dialog.getYear());
            boolean success = model.addVehicle(newVehicle);
            if(success) {
                JOptionPane.showMessageDialog(view, "Kendaraan berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadAndDisplayVehicles();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal menambahkan kendaraan. No. Polisi mungkin sudah ada.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadAndDisplayVehicles() {
        new SwingWorker<List<Vehicle>, Void>() {
            @Override protected List<Vehicle> doInBackground() { return model.getVehiclesByCustomerId(currentCustomer.id); }
            @Override protected void done() {
                try {
                    List<Vehicle> vehicles = get();
                    view.displayVehicles(vehicles);
                    view.updateDashboardData(vehicles.size(), -1);
                    JComboBox<Vehicle> vCombo = view.getBookingVehicleComboBox();
                    Vehicle selectedVehicle = (Vehicle) vCombo.getSelectedItem();
                    vCombo.removeAllItems();
                    vCombo.addItem(new Vehicle(null,null,"- Pilih Kendaraan -", "", "", 0));
                    vehicles.forEach(vCombo::addItem);
                    if(selectedVehicle != null) {
                        for(int i = 0; i < vCombo.getItemCount(); i++){
                            if(vCombo.getItemAt(i).id != null && vCombo.getItemAt(i).id.equals(selectedVehicle.id)){
                                vCombo.setSelectedIndex(i);
                                break;
                            }
                        }
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    private void loadServicesForCategory() {
        Object selectedItem = view.getBookingServiceCategoryComboBox().getSelectedItem();
        JComboBox<Service> serviceCombo = view.getBookingServiceComboBox();
        serviceCombo.removeAllItems();
        serviceCombo.addItem(new Service(null, "- Pilih Jasa -", 0));
        if (selectedItem instanceof Service) {
            Service category = (Service) selectedItem;
            if (category.id != null) {
                new SwingWorker<List<Service>, Void>() {
                    @Override protected List<Service> doInBackground() { return model.getServicesByCategoryId(category.id); }
                    @Override protected void done() { try { get().forEach(serviceCombo::addItem); } catch (Exception e) { e.printStackTrace(); } }
                }.execute();
            }
        }
    }

    private void loadPartsForCategory() {
        Object selectedItem = view.getBookingPartCategoryComboBox().getSelectedItem();
        JComboBox<Part> partCombo = view.getBookingPartComboBox();
        partCombo.removeAllItems();
        partCombo.addItem(new Part(null, "- Pilih Suku Cadang -", 0, 0));
        if (selectedItem instanceof Part) {
            Part category = (Part) selectedItem;
            if (category.id != null) {
                new SwingWorker<List<Part>, Void>() {
                    @Override protected List<Part> doInBackground() { return model.getPartsByCategoryId(category.id); }
                    @Override protected void done() { try { get().forEach(partCombo::addItem); } catch (Exception e) { e.printStackTrace(); } }
                }.execute();
            }
        }
    }

    private void addServiceToBooking() {
        Object selectedItem = view.getBookingServiceComboBox().getSelectedItem();
        if (selectedItem instanceof Service) {
            Service service = (Service) selectedItem;
            if (service.id != null) {
                currentBookingItems.add(new WorkOrderItem(service.id, "Jasa: " + service.name, "service", 1, service.price));
                refreshBookingTable();
            }
        }
    }

    private void addPartToBooking() {
        Object selectedItem = view.getBookingPartCategoryComboBox().getSelectedItem();
        if (selectedItem instanceof Part) {
            Part part = (Part) selectedItem;
            if (part.id != null) {
                String qtyStr = JOptionPane.showInputDialog(view, "Masukkan jumlah untuk " + part.name + ":", "1");
                try {
                    int qty = Integer.parseInt(qtyStr);
                    if (qty > 0 && qty <= part.stock) {
                        currentBookingItems.add(new WorkOrderItem(part.id, part.name, "part", qty, part.price));
                        refreshBookingTable();
                    } else {
                        JOptionPane.showMessageDialog(view, "Jumlah tidak valid atau melebihi stok.", "Error", JOptionPane.WARNING_MESSAGE);
                    }
                } catch (NumberFormatException e) { /* Handles cancel or invalid input */ }
            }
        }
    }

    private void clearBooking() {
        currentBookingItems.clear();
        view.clearBookingForm();
        refreshBookingTable();
    }

    private void refreshBookingTable() {
        DefaultTableModel tableModel = view.getBookingItemsTableModel();
        tableModel.setRowCount(0);
        double total = 0;
        for (WorkOrderItem item : currentBookingItems) {
            double subtotal = item.price * item.quantity;
            tableModel.addRow(new Object[]{item.name, String.format("%,.0f", item.price), item.quantity, String.format("%,.0f", subtotal)});
            total += subtotal;
        }
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        view.getBookingTotalLabel().setText("Total Estimasi: " + currencyFormat.format(total));
    }

    private void submitBooking() {
        if (!(view.getBookingVehicleComboBox().getSelectedItem() instanceof Vehicle) || ((Vehicle)view.getBookingVehicleComboBox().getSelectedItem()).id == null) {
            JOptionPane.showMessageDialog(view, "Harap pilih kendaraan terlebih dahulu.", "Input Error", JOptionPane.WARNING_MESSAGE); return;
        }
        if (currentBookingItems.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Harap tambahkan setidaknya satu jasa atau suku cadang.", "Input Error", JOptionPane.WARNING_MESSAGE); return;
        }
        if (view.getBookingComplaint().trim().isEmpty()) {
            JOptionPane.showMessageDialog(view, "Harap jelaskan keluhan utama Anda.", "Input Error", JOptionPane.WARNING_MESSAGE); return;
        }

        new SwingWorker<Boolean, Void>() {
            Technician availableTechnician;
            WorkOrder newWorkOrder;
            @Override protected Boolean doInBackground() throws Exception {
                availableTechnician = model.findAvailableTechnician();
                if (availableTechnician == null) return false;

                String woId = "WO-" + new SimpleDateFormat("yyMMdd-HHmmss").format(new java.util.Date());
                Vehicle selectedVehicle = (Vehicle) view.getBookingVehicleComboBox().getSelectedItem();
                double totalAmount = currentBookingItems.stream().mapToDouble(item -> item.price * item.quantity).sum();
                newWorkOrder = new WorkOrder(woId, selectedVehicle.id, selectedVehicle.plateNumber, null, view.getBookingComplaint(), totalAmount, "pending");

                return model.createWorkOrderFromBooking(newWorkOrder, currentBookingItems, currentCustomer.id, selectedVehicle.id, availableTechnician.id);
            }
            @Override protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(view, "Booking berhasil dibuat dengan ID: " + newWorkOrder.id + "\nTeknisi yang akan menangani: " + availableTechnician.name, "Booking Sukses", JOptionPane.INFORMATION_MESSAGE);
                        clearBooking();
                        loadAndDisplayHistory();
                    } else {
                        if (availableTechnician == null) {
                            JOptionPane.showMessageDialog(view, "Mohon maaf, semua teknisi sedang sibuk. Silakan coba beberapa saat lagi.", "Booking Gagal", JOptionPane.ERROR_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(view, "Terjadi kesalahan saat menyimpan booking.", "Error Database", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    private void loadAndDisplayHistory() {
        new SwingWorker<List<WorkOrder>, Void>() {
            @Override protected List<WorkOrder> doInBackground() { return model.getWorkOrdersByCustomerId(currentCustomer.id); }
            @Override protected void done() {
                try {
                    List<WorkOrder> workOrders = get();
                    view.displayHistory(workOrders);
                    view.updateDashboardData(-1, workOrders.size());
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    class SidebarActionListener implements ActionListener {
        @Override public void actionPerformed(ActionEvent e) {
            String command = e.getActionCommand();
            if ("logout".equals(command)) {
                int response = JOptionPane.showConfirmDialog(view, "Apakah Anda yakin ingin logout?", "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
                if (response == JOptionPane.YES_OPTION) {
                    refreshTimer.stop();
                    view.dispose();
                    LoginView loginView = new LoginView();
                    new LoginController(loginView, new DataAccessObject());
                    loginView.setVisible(true);
                }
            }
        }
    }

    private void handleEditProfile() { view.setProfileFieldsEditable(true); }
    private void handleCancelEditProfile() { view.displayProfile(currentCustomer); view.setProfileFieldsEditable(false); }

    private void handleSaveProfile() {
        String newEmail = view.getProfileEmail(); String newPhone = view.getProfilePhone();
        if (newEmail.trim().isEmpty() || !newEmail.contains("@")) {
            JOptionPane.showMessageDialog(view, "Format email tidak valid.", "Input Error", JOptionPane.WARNING_MESSAGE); return;
        }
        if (newPhone.trim().isEmpty() || !newPhone.matches("\\d{10,15}")) {
            JOptionPane.showMessageDialog(view, "Format telepon tidak valid (hanya angka, 10-15 digit).", "Input Error", JOptionPane.WARNING_MESSAGE); return;
        }

        boolean success = model.updateCustomerProfile(currentCustomer.id, newEmail, newPhone);
        if (success) {
            currentCustomer.email = newEmail; currentCustomer.phone = newPhone;
            view.displayProfile(currentCustomer);
            view.setProfileFieldsEditable(false);
            JOptionPane.showMessageDialog(view, "Profil berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(view, "Gagal memperbarui profil.", "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void showWorkOrderDetails(String workOrderId) {
        view.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() {
                WorkOrder wo = model.getWorkOrdersByCustomerId(currentCustomer.id).stream()
                        .filter(w -> w.id.equals(workOrderId)).findFirst().orElse(null);
                if (wo != null) {
                    List<WorkOrderItem> items = model.getDetailsByWorkOrderId(workOrderId);
                    return new Object[]{wo, items};
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    Object[] result = get();
                    if(result != null) {
                        NotificationService.showDetailsPopup((WorkOrder)result[0], (List<WorkOrderItem>)result[1], view);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    view.setCursor(Cursor.getDefaultCursor());
                }
            }
        }.execute();
    }
}
