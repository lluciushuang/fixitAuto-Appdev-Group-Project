package controller;

import view.MainFrame;
import javax.swing.*;

import view.MainFrame;
import javax.swing.*;

public class MainController {

    private MainFrame mainFrame;

    public MainController() {

        this.mainFrame = new MainFrame();

        new DashboardController(mainFrame);
        new CustomerController(mainFrame);
        new VehicleController(mainFrame);
        new TechnicianController(mainFrame);
        new ServiceController(mainFrame);
        new PartController(mainFrame);
        new WorkOrderController(mainFrame);

        mainFrame.addPropertyChangeListener("viewChange", evt -> {
            String viewName = (String) evt.getNewValue();
            mainFrame.switchToView(viewName);
        });
    }

    public void showMainFrame() {
        SwingUtilities.invokeLater(() -> mainFrame.setVisible(true));
    }
}