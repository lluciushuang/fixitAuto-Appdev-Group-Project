package controller;

import model.DataAccessObject;
import view.LoginView;
import view.SignUpView;
import javax.swing.*;
import java.util.regex.Pattern;

public class SignUpController {
    private final SignUpView view;
    private final DataAccessObject model;
    private final LoginView loginView;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);

    public SignUpController(SignUpView view, DataAccessObject model, LoginView loginView) {
        this.view = view;
        this.model = model;
        this.loginView = loginView;

        this.view.addRegisterListener(e -> performRegistration());
        this.view.addBackToLoginListener(e -> backToLogin());
    }

    private void performRegistration() {
        String fullName = view.getFullName();
        String username = view.getUsername();
        String email = view.getEmail();
        String phone = view.getPhone();
        String password = view.getPassword();
        String confirmPassword = view.getConfirmPassword();

        if (fullName.trim().isEmpty() || username.trim().isEmpty() || email.trim().isEmpty() ||
                phone.trim().isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Semua field harus diisi!", "Error Validasi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(view, "Password dan Konfirmasi Password tidak cocok!", "Error Validasi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            JOptionPane.showMessageDialog(view, "Format email tidak valid.", "Error Validasi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!phone.matches("\\d{10,15}")) {
            JOptionPane.showMessageDialog(view, "Format telepon tidak valid (hanya angka, 10-15 digit).", "Error Validasi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        new SwingWorker<Boolean, String>() {
            private String errorMessage = null;

            @Override
            protected Boolean doInBackground() throws Exception {
                if (model.isUsernameExists(username)) {
                    errorMessage = "Username '" + username + "' sudah digunakan. Silakan pilih username lain.";
                    return false;
                }
                return model.registerNewCustomer(fullName, username, password, email, phone);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(view, "Pendaftaran berhasil! Silakan login dengan akun baru Anda.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                        backToLogin();
                    } else {
                        String message = (errorMessage != null) ? errorMessage : "Terjadi kesalahan saat pendaftaran.";
                        JOptionPane.showMessageDialog(view, message, "Pendaftaran Gagal", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(view, "Terjadi kesalahan tak terduga.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void backToLogin() {
        view.dispose();
        loginView.setVisible(true);
    }
}