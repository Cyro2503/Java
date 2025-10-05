/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package views;

import java.awt.*;
import java.sql.*;
import java.util.Vector;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import utils.AppManager;
import utils.DBConnection;

public class SanPhamPanel extends JPanel {
    private JTable sanPhamTable;
    private DefaultTableModel tableModel;
    private JButton addButton, editButton, deleteButton, clearButton, searchButton;
    private JTextField txtTenSanPham, txtDonGia, txtSearch;

    public SanPhamPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(new String[]{"ID", "Tên Sản Phẩm", "Đơn Giá"}, 0);
        sanPhamTable = new JTable(tableModel);
        add(new JScrollPane(sanPhamTable), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin sản phẩm"));
        txtTenSanPham = new JTextField();
        txtDonGia = new JTextField();
        formPanel.add(new JLabel("Tên Sản Phẩm:"));
        formPanel.add(txtTenSanPham);
        formPanel.add(new JLabel("Đơn Giá:"));
        formPanel.add(txtDonGia);
       
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        addButton = new JButton("Thêm");
        editButton = new JButton("Sửa");
        deleteButton = new JButton("Xóa");
        clearButton = new JButton("Làm mới");
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 12);
    
        addButton.setBackground(new Color(40, 167, 69)); 
        addButton.setForeground(Color.WHITE);
        addButton.setFont(buttonFont);

        editButton.setBackground(new Color(255, 193, 7)); 
        editButton.setForeground(Color.WHITE);
        editButton.setFont(buttonFont);

        deleteButton.setBackground(new Color(220, 53, 69)); 
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFont(buttonFont);

        clearButton.setBackground(new Color(108, 117, 125)); 
        clearButton.setForeground(Color.WHITE);
        clearButton.setFont(buttonFont);
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        JPanel eastPanel = new JPanel(new BorderLayout());
        eastPanel.add(formPanel, BorderLayout.NORTH);
        eastPanel.add(buttonPanel, BorderLayout.CENTER);
        add(eastPanel, BorderLayout.EAST);
        
        add(createSearchPanel(), BorderLayout.NORTH);
        searchButton.addActionListener(e -> searchSanPham());
        loadData();

        addButton.addActionListener(e -> addSanPham());
        editButton.addActionListener(e -> editSanPham());
        deleteButton.addActionListener(e -> deleteSanPham());
        clearButton.addActionListener(e -> clearForm());
        sanPhamTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && sanPhamTable.getSelectedRow() != -1) {
                int row = sanPhamTable.getSelectedRow();
                txtTenSanPham.setText(tableModel.getValueAt(row, 1).toString());
                txtDonGia.setText(tableModel.getValueAt(row, 2).toString());
            }
        });
    }

    private void loadData() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM sanpham";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getInt("id"), rs.getString("tenSanPham"), rs.getDouble("donGia")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void clearForm() {
        txtTenSanPham.setText("");
        txtDonGia.setText("");
        sanPhamTable.clearSelection();
    }

    private void addSanPham() {
        if (txtTenSanPham.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Tên sản phẩm không được để trống.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
        return;
    }
    double donGia;
    try {
        donGia = Double.parseDouble(txtDonGia.getText());
        if (donGia < 0) {
            JOptionPane.showMessageDialog(this, "Đơn giá không được là số âm.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Đơn giá phải là một con số hợp lệ.", "Lỗi Định Dạng", JOptionPane.ERROR_MESSAGE);
        return;
    }
        String sql = "INSERT INTO sanpham (tenSanPham, donGia) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, txtTenSanPham.getText());
            pstmt.setDouble(2, donGia);
            pstmt.executeUpdate();
            loadData();
            AppManager.chamCongPanel.loadSanPhamComboBox();
            JOptionPane.showMessageDialog(this, "Thêm sản phẩm thành công!");
            clearForm();
        } catch (SQLException e) {
        if (e.getErrorCode() == 1062) { 
             JOptionPane.showMessageDialog(this, "Tên sản phẩm này đã tồn tại!", "Lỗi Trùng lặp", JOptionPane.ERROR_MESSAGE);
        } else {
             JOptionPane.showMessageDialog(this, "Lỗi SQL: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    }

    private void editSanPham() {
        int selectedRow = sanPhamTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm để sửa.");
            return;
        }
        if (txtTenSanPham.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Tên sản phẩm không được để trống.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
        return;
    }
    double donGia;
    try {
        donGia = Double.parseDouble(txtDonGia.getText());
        if (donGia < 0) {
            JOptionPane.showMessageDialog(this, "Đơn giá không được là số âm.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Đơn giá phải là một con số hợp lệ.", "Lỗi Định Dạng", JOptionPane.ERROR_MESSAGE);
        return;
    }
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String sql = "UPDATE sanpham SET tenSanPham=?, donGia=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, txtTenSanPham.getText());
            pstmt.setDouble(2, Double.parseDouble(txtDonGia.getText()));
            pstmt.setInt(3, id);
            pstmt.executeUpdate();
            loadData();
            AppManager.chamCongPanel.loadSanPhamComboBox();
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            clearForm();
        } catch (SQLException e) {
         if (e.getErrorCode() == 1062) {
             JOptionPane.showMessageDialog(this, "Tên sản phẩm này đã tồn tại!", "Lỗi Trùng lặp", JOptionPane.ERROR_MESSAGE);
        } else {
             JOptionPane.showMessageDialog(this, "Lỗi SQL: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}

    private void deleteSanPham() {
        int selectedRow = sanPhamTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm để xóa.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            String sql = "DELETE FROM sanpham WHERE id=?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
                loadData();
                AppManager.chamCongPanel.loadSanPhamComboBox();
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                clearForm();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Lỗi khi xóa. Sản phẩm có thể đang được sử dụng.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private JPanel createSearchPanel() {
    JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    searchPanel.setBorder(new EmptyBorder(0, 0, 10, 0)); 
    txtSearch = new JTextField(25);
    searchButton = new JButton("Tìm theo Tên");
    searchPanel.add(new JLabel("Tìm kiếm sản phẩm:"));
    searchPanel.add(txtSearch);
    searchPanel.add(searchButton);
    
    return searchPanel;
}

private void searchSanPham() {
    String searchText = txtSearch.getText();
    tableModel.setRowCount(0);
    String sql = "SELECT * FROM sanpham WHERE tenSanPham LIKE ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, "%" + searchText + "%");
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) {
            tableModel.addRow(new Object[]{rs.getInt("id"), rs.getString("tenSanPham"), rs.getDouble("donGia")});
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi tìm kiếm: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
}
