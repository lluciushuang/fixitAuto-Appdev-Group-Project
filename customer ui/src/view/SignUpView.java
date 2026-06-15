package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

public class SignUpView extends JFrame {
    private JTextField fullNameField, usernameField, emailField, phoneField;
    private JPasswordField passwordField, confirmPasswordField;
    private JButton registerButton, backToLoginButton;

    public SignUpView() {
        setTitle("FixIt Auto - Pendaftaran Pelanggan Baru");
        setSize(450, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(236, 240, 241));
        mainPanel.setBorder(new EmptyBorder(20, 40, 20, 40));
        add(mainPanel, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel titleLabel = new JLabel("Buat Akun Baru", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        mainPanel.add(titleLabel, gbc);

        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 0, 0);

        mainPanel.add(new JLabel("Nama Lengkap:"), gbc);
        fullNameField = new JTextField(20);
        mainPanel.add(fullNameField, gbc);

        mainPanel.add(new JLabel("Username:"), gbc);
        usernameField = new JTextField(20);
        mainPanel.add(usernameField, gbc);

        mainPanel.add(new JLabel("Email:"), gbc);
        emailField = new JTextField(20);
        mainPanel.add(emailField, gbc);

        mainPanel.add(new JLabel("Nomor Telepon:"), gbc);
        phoneField = new JTextField(20);
        mainPanel.add(phoneField, gbc);

        mainPanel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(20);
        mainPanel.add(passwordField, gbc);

        mainPanel.add(new JLabel("Konfirmasi Password:"), gbc);
        confirmPasswordField = new JPasswordField(20);
        mainPanel.add(confirmPasswordField, gbc);

        gbc.insets = new Insets(20, 0, 0, 0);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        registerButton = new JButton("Daftar");
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerButton.setBackground(new Color(39, 174, 96));
        registerButton.setForeground(Color.BLACK);
        registerButton.setPreferredSize(new Dimension(200, 40));
        mainPanel.add(registerButton, gbc);

        gbc.insets = new Insets(10, 0, 0, 0);
        backToLoginButton = new JButton("Kembali ke Login");
        mainPanel.add(backToLoginButton, gbc);
    }

    public String getFullName() { return fullNameField.getText(); }
    public String getUsername() { return usernameField.getText(); }
    public String getEmail() { return emailField.getText(); }
    public String getPhone() { return phoneField.getText(); }
    public String getPassword() { return new String(passwordField.getPassword()); }
    public String getConfirmPassword() { return new String(confirmPasswordField.getPassword()); }

    public void addRegisterListener(ActionListener listener) {
        registerButton.addActionListener(listener);
    }
    public void addBackToLoginListener(ActionListener listener) {
        backToLoginButton.addActionListener(listener);
    }
}