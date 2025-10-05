/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package views;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.Vector;
import models.NhanVien;
import models.SanPham;
import utils.DBConnection;

public class ChamCongPanel extends JPanel {

    private JComboBox<NhanVien> comboNhanVien;
    private JComboBox<SanPham> comboSanPham;
    private JTextField txtSoLuong;
    private JButton addButton, editButton, deleteButton;
    private JTable chamCongTable;
    private DefaultTableModel tableModel;
    private DatePicker datePickerChamCong;

    public ChamCongPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        editButton = new JButton("Sửa Số Lượng");
        deleteButton = new JButton("Xóa Mục Đã Chọn");
        
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Ghi nhận Chấm công Sản phẩm"));
        
        comboNhanVien = new JComboBox<>();
        comboSanPham = new JComboBox<>();
        txtSoLuong = new JTextField();
        DatePickerSettings dateSettings = new DatePickerSettings();
        dateSettings.setFormatForDatesCommonEra("yyyy-MM-dd");
        datePickerChamCong = new DatePicker(dateSettings);
        datePickerChamCong.setDateToToday();
        addButton = new JButton("Ghi nhận");

        formPanel.add(new JLabel("Chọn Nhân viên:"));
        formPanel.add(comboNhanVien);
        formPanel.add(new JLabel("Chọn Sản phẩm:"));
        formPanel.add(comboSanPham);
        formPanel.add(new JLabel("Số lượng hoàn thành:"));
        formPanel.add(txtSoLuong);
        formPanel.add(new JLabel("Ngày:"));
        formPanel.add(datePickerChamCong);
        formPanel.add(new JLabel()); 
        formPanel.add(addButton);

        add(formPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Tên Nhân Viên", "Tên Sản Phẩm", "Số Lượng", "Ngày"}, 0);
        chamCongTable = new JTable(tableModel);
        add(new JScrollPane(chamCongTable), BorderLayout.CENTER);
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

        loadComboBoxData();
        loadRecentChamCong();
        
        loadNhanVienComboBox();
        loadSanPhamComboBox();
        loadRecentChamCong();
        
        addButton.addActionListener(e -> addChamCong());
        editButton.addActionListener(e -> editChamCong());
        deleteButton.addActionListener(e -> deleteChamCong());
    }
    
    public void loadSanPhamComboBox() {
        comboSanPham.removeAllItems(); 
        String sqlSP = "SELECT * FROM sanpham ORDER BY tenSanPham ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlSP)) {
            while (rs.next()) {
                SanPham sp = new SanPham(
                    rs.getInt("id"),
                    rs.getString("tenSanPham"),
                    rs.getDouble("donGia")
                );
                comboSanPham.addItem(sp);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void loadNhanVienComboBox() {
        comboNhanVien.removeAllItems();
        String sqlNV = "SELECT * FROM nhanvien WHERE trangThai = 'Đang làm việc' ORDER BY hoTen ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlNV)) {
            while (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setId(rs.getInt("id"));
                nv.setHoTen(rs.getString("hoTen"));
                comboNhanVien.addItem(nv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadComboBoxData() {
        String sqlNV = "SELECT id, hoTen FROM nhanvien WHERE trangThai = 'Đang làm việc'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlNV)) {
            while (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setId(rs.getInt("id"));
                nv.setHoTen(rs.getString("hoTen"));
                comboNhanVien.addItem(nv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sqlSP = "SELECT id, tenSanPham FROM sanpham";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlSP)) {
            while (rs.next()) {
                SanPham sp = new SanPham();
                sp.setId(rs.getInt("id"));
                sp.setTenSanPham(rs.getString("tenSanPham"));
                comboSanPham.addItem(sp);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadRecentChamCong() {
        tableModel.setRowCount(0);
        String sql = "SELECT c.id, n.hoTen, s.tenSanPham, c.soLuong, c.ngayChamCong " +
                     "FROM chamcongsanpham c " +
                     "JOIN nhanvien n ON c.id_nhanvien = n.id " +
                     "JOIN sanpham s ON c.id_sanpham = s.id " +
                     "ORDER BY c.ngayChamCong DESC, c.id DESC LIMIT 100";
        try(Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("hoTen"),
                    rs.getString("tenSanPham"),
                    rs.getInt("soLuong"),
                    rs.getDate("ngayChamCong")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private boolean validateInput() {
    if (comboNhanVien.getSelectedItem() == null) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn một nhân viên.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
        return false;
    }
    if (comboSanPham.getSelectedItem() == null) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn một sản phẩm.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
        return false;
    }
    if (datePickerChamCong.getDate() == null) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn ngày chấm công.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
        return false;
    }
    try {
        int soLuong = Integer.parseInt(txtSoLuong.getText());
        if (soLuong <= 0) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là một số nguyên dương.", "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Số lượng phải là một con số.", "Lỗi Định Dạng", JOptionPane.ERROR_MESSAGE);
        return false;
    }
    return true;
}
/*
    author Cyrochanh - github:Cyro2503 (Trần Thanh Sơn)
    */
    private void addChamCong() {
        if (!validateInput()) {
        return;
    }
        NhanVien selectedNV = (NhanVien) comboNhanVien.getSelectedItem();
        SanPham selectedSP = (SanPham) comboSanPham.getSelectedItem();
        if (selectedNV == null || selectedSP == null || txtSoLuong.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin.");
            return;
        }

        String sql = "INSERT INTO chamcongsanpham (id_nhanvien, id_sanpham, soLuong, ngayChamCong) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, selectedNV.getId());
            pstmt.setInt(2, selectedSP.getId());
            pstmt.setInt(3, Integer.parseInt(txtSoLuong.getText()));
            pstmt.setDate(4, Date.valueOf(datePickerChamCong.getDate()));
            
            pstmt.executeUpdate();
            loadRecentChamCong();
            txtSoLuong.setText("");
            JOptionPane.showMessageDialog(this, "Ghi nhận chấm công thành công!");

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là một con số!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi ghi nhận: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void editChamCong() {
    int selectedRow = chamCongTable.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn một mục để sửa.", "Thông báo", JOptionPane.WARNING_MESSAGE);
        return;
    }
    String soLuongCu = chamCongTable.getValueAt(selectedRow, 3).toString();
    String soLuongMoiStr = JOptionPane.showInputDialog(this, "Nhập số lượng mới:", soLuongCu);

    if (soLuongMoiStr != null && !soLuongMoiStr.isEmpty()) {
        try {
            int soLuongMoi = Integer.parseInt(soLuongMoiStr);
            if (soLuongMoi <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải là số dương.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int id = (int) chamCongTable.getValueAt(selectedRow, 0);
            String sql = "UPDATE chamcongsanpham SET soLuong = ? WHERE id = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, soLuongMoi);
                pstmt.setInt(2, id);
                pstmt.executeUpdate();
                loadRecentChamCong(); 
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là một con số.", "Lỗi Định Dạng", JOptionPane.ERROR_MESSAGE);
        }
    }
}

private void deleteChamCong() {
    int selectedRow = chamCongTable.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn một mục để xóa.", "Thông báo", JOptionPane.WARNING_MESSAGE);
        return;
    }

    if (JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa mục này không?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
        int id = (int) chamCongTable.getValueAt(selectedRow, 0);
        String sql = "DELETE FROM chamcongsanpham WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            loadRecentChamCong(); 
            JOptionPane.showMessageDialog(this, "Xóa thành công!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
}
