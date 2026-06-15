package controller;

import model.Customer;
import model.DataAccessObject;
import model.User;
import view.DashboardView;
import view.LoginView;
import view.SignUpView; // <-- IMPORT BARU

import javax.swing.*;
import java.awt.*;

public class LoginController {
    private final LoginView view;
    private final DataAccessObject model;

    public LoginController(LoginView view, DataAccessObject model) {
        this.view = view;
        this.model = model;
        this.view.addLoginListener(e -> performLogin());
        this.view.addGoToRegisterListener(e -> goToRegister());
    }

    private void goToRegister() {
        view.setVisible(false);
        SignUpView signUpView = new SignUpView();
        new SignUpController(signUpView, model, view);
        signUpView.setVisible(true);
    }

    private void performLogin() {
        String username = view.getUsername();
        String password = view.getPassword();

        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            JOptionPane.showMessageDialog(view, "Username dan password tidak boleh kosong.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        view.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() {
                return model.authenticateUser(username, password);
            }

            @Override
            protected void done() {
                view.setCursor(Cursor.getDefaultCursor());
                try {
                    User user = get();
                    if (user == null) {
                        JOptionPane.showMessageDialog(view, "Username atau password salah, atau akun bukan tipe Pelanggan.", "Login Gagal", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    Customer customer = model.getCustomerById(user.customerId);
                    if (customer == null) {
                        JOptionPane.showMessageDialog(view, "Login Gagal: Data profil pelanggan tidak ditemukan.", "Error Data", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    view.dispose();
                    DashboardView dashboardView = new DashboardView(customer);
                    new DashboardController(dashboardView, model, customer);
                    dashboardView.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(view, "Terjadi kesalahan saat login.", "Login Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}