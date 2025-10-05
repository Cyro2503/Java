/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package views; 

import utils.DBConnection; 
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JCheckBox showPasswordCheckBox;

    public LoginFrame() {
    setTitle("Đăng nhập Hệ thống");
    setSize(380, 350);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocationRelativeTo(null);
    setResizable(false);
    
    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    mainPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
    this.setContentPane(mainPanel);

    JLabel titleLabel = new JLabel("ĐĂNG NHẬP", SwingConstants.CENTER);
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
    titleLabel.setForeground(new Color(60, 63, 65));
    mainPanel.add(titleLabel, BorderLayout.NORTH);

    JPanel formPanel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel userLabel = new JLabel("Tài khoản:");
    userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.anchor = GridBagConstraints.WEST;
    formPanel.add(userLabel, gbc);

    txtUsername = new JTextField(20); 
    txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    gbc.gridy = 1;
    gbc.weightx = 1.0; 
    formPanel.add(txtUsername, gbc);

    JLabel passLabel = new JLabel("Mật khẩu:");
    passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    gbc.gridy = 2;
    gbc.weightx = 0; 
    formPanel.add(passLabel, gbc);

    txtPassword = new JPasswordField(20);
    txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    gbc.gridy = 3;
    gbc.weightx = 1.0; 
    formPanel.add(txtPassword, gbc);

    showPasswordCheckBox = new JCheckBox("Hiện mật khẩu");
    gbc.gridy = 4;
    gbc.weightx = 0; 
    gbc.fill = GridBagConstraints.NONE; 
    formPanel.add(showPasswordCheckBox, gbc);
    
    mainPanel.add(formPanel, BorderLayout.CENTER);

    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    btnLogin = new JButton("Đăng nhập");
    btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
    btnLogin.setBackground(new Color(59, 89, 182));
    btnLogin.setForeground(Color.WHITE);
    btnLogin.setFocusPainted(false);
    btnLogin.setPreferredSize(new Dimension(200, 40));
    buttonPanel.add(btnLogin);
    mainPanel.add(buttonPanel, BorderLayout.SOUTH);

    btnLogin.addActionListener(this::performLogin);
    txtPassword.addActionListener(this::performLogin);
  
    showPasswordCheckBox.addActionListener(e -> {
        if (showPasswordCheckBox.isSelected()) {
            txtPassword.setEchoChar((char) 0);
        } else {
            txtPassword.setEchoChar('•');
        }
    });
}

    private void performLogin(ActionEvent e) {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (checkLogin(username, password)) {
            this.dispose();
            
            SwingUtilities.invokeLater(() -> {
                new MainFrame().setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập hoặc mật khẩu không đúng!", "Lỗi Đăng nhập", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean checkLogin(String username, String password) {
        String sql = "SELECT * FROM taikhoan WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (conn == null) return false;
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next(); 
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}
