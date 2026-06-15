package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

public class LoginView extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton goToRegisterButton;

    public LoginView() {
        setTitle("FixIt Auto - Login Pelanggan");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(52, 73, 94));
        mainPanel.setBorder(new EmptyBorder(40, 40, 40, 40));
        add(mainPanel, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel logoLabel = new JLabel("🔧 FixIt Auto", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        logoLabel.setForeground(Color.WHITE);
        mainPanel.add(logoLabel, gbc);

        JLabel subtitleLabel = new JLabel("Silakan login untuk mengakses portal Anda", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(236, 240, 241));
        gbc.insets = new Insets(0, 0, 30, 0);
        mainPanel.add(subtitleLabel, gbc);

        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        mainPanel.add(new JLabel("Username:") {{ setForeground(Color.WHITE); }}, gbc);
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mainPanel.add(usernameField, gbc);

        mainPanel.add(Box.createVerticalStrut(10), gbc);

        mainPanel.add(new JLabel("Password:") {{ setForeground(Color.WHITE); }}, gbc);
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mainPanel.add(passwordField, gbc);

        gbc.insets = new Insets(30, 0, 0, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(new Color(41, 128, 185));
        loginButton.setForeground(Color.BLACK);
        loginButton.setFocusPainted(false);
        loginButton.setPreferredSize(new Dimension(120, 40));
        mainPanel.add(loginButton, gbc);

        gbc.insets = new Insets(10, 0, 0, 0);
        goToRegisterButton = new JButton("Belum punya akun? Daftar");
        goToRegisterButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        goToRegisterButton.setForeground(Color.WHITE);
        goToRegisterButton.setOpaque(false);
        goToRegisterButton.setContentAreaFilled(false);
        goToRegisterButton.setBorderPainted(false);
        goToRegisterButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        mainPanel.add(goToRegisterButton, gbc);
    }

    public String getUsername() { return usernameField.getText(); }
    public String getPassword() { return new String(passwordField.getPassword()); }
    public void addLoginListener(ActionListener listener) {
        loginButton.addActionListener(listener);
    }
    public void addGoToRegisterListener(ActionListener listener) {
        goToRegisterButton.addActionListener(listener);
    }
}