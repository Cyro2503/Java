/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package views;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.sql.*;
import java.time.Year;
import java.util.Vector;
import utils.DBConnection;

public class BangLuongPanel extends JPanel {
    private JComboBox<Integer> comboThang, comboNam;
    private JButton btnTinhLuong, btnLuuTamUng, btnChotLuong, btnXuatBaoCao, btnTinhLaiLuong;
    private JTable bangLuongTable;
    private DefaultTableModel tableModel;
    private JLabel lblTongLuong, lblTongTamUng, lblTongThucLanh;
    
    public BangLuongPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.add(new JLabel("Tháng:"));
        comboThang = new JComboBox<>();
        for (int i = 1; i <= 12; i++) {
            comboThang.addItem(i);
        }
        controlPanel.add(comboThang);
        controlPanel.add(new JLabel("Năm:"));
        comboNam = new JComboBox<>();
        int currentYear = Year.now().getValue();
        for (int i = currentYear - 5; i <= currentYear + 5; i++) {
            comboNam.addItem(i);
        }
        comboNam.setSelectedItem(currentYear);
        controlPanel.add(comboNam);

        btnTinhLuong = new JButton("Xem/Tính Lương");
        btnLuuTamUng = new JButton("Cập nhật Tạm ứng");
        btnChotLuong = new JButton("Chốt & Lưu Bảng Lương");
        btnXuatBaoCao = new JButton("Xuất Báo cáo");
        btnTinhLaiLuong = new JButton("Tính lại & Cập nhật Lương");
        
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 12);
        btnTinhLuong.setBackground(new Color(23, 162, 184)); 
        btnTinhLuong.setForeground(Color.WHITE);
        btnTinhLuong.setFont(buttonFont);

        btnLuuTamUng.setBackground(new Color(255, 193, 7)); 
        btnLuuTamUng.setForeground(Color.WHITE);
        btnLuuTamUng.setFont(buttonFont);
    
        btnChotLuong.setBackground(new Color(40, 167, 69)); 
        btnChotLuong.setForeground(Color.WHITE);
        btnChotLuong.setFont(buttonFont);

        btnTinhLaiLuong.setBackground(new Color(220, 53, 69)); 
        btnTinhLaiLuong.setForeground(Color.WHITE);
        btnTinhLaiLuong.setFont(buttonFont);
    
        btnXuatBaoCao.setBackground(new Color(108, 117, 125)); 
        btnXuatBaoCao.setForeground(Color.WHITE);
        btnXuatBaoCao.setFont(buttonFont);
    
        controlPanel.add(btnTinhLuong);
        controlPanel.add(btnLuuTamUng);
        controlPanel.add(btnChotLuong);
        controlPanel.add(btnXuatBaoCao);
        controlPanel.add(btnTinhLaiLuong);
        add(controlPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID NV", "Tên Nhân Viên", "Tổng Lương SP", "Tạm Ứng", "Thực Lãnh", "Trạng thái"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        bangLuongTable = new JTable(tableModel);
        add(new JScrollPane(bangLuongTable), BorderLayout.CENTER);

        btnTinhLuong.addActionListener(e -> tinhLuong());
        btnLuuTamUng.addActionListener(e -> luuTamUng());
        btnChotLuong.addActionListener(e -> chotBangLuong());
        btnXuatBaoCao.addActionListener(e -> xuatBaoCao());
        btnTinhLaiLuong.addActionListener(e -> tinhLaiLuong());
        add(createSummaryPanel(), BorderLayout.SOUTH);
        
        bangLuongTable.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            if (evt.getClickCount() == 2) { 
                showChiTietChamCong();
            }
        }
    });
    }
    
    private JPanel createSummaryPanel() {
    JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 5));
    summaryPanel.setBorder(BorderFactory.createTitledBorder("Tổng kết"));
    
    lblTongLuong = new JLabel("Tổng Lương SP: 0");
    lblTongTamUng = new JLabel("Tổng Tạm Ứng: 0");
    lblTongThucLanh = new JLabel("Tổng Thực Lãnh: 0");
    
    Font summaryFont = new Font("Segoe UI", Font.BOLD, 14);
    lblTongLuong.setFont(summaryFont);
    lblTongTamUng.setFont(summaryFont);
    lblTongThucLanh.setFont(summaryFont);
    
    summaryPanel.add(lblTongLuong);
    summaryPanel.add(lblTongTamUng);
    summaryPanel.add(lblTongThucLanh);
    
    return summaryPanel;
}

    private void tinhLuong() {
    tableModel.setRowCount(0);
    int thang = (int) comboThang.getSelectedItem();
    int nam = (int) comboNam.getSelectedItem();

    double totalLuong = 0, totalTamUng = 0, totalThucLanh = 0;

    String sql = "SELECT " +
                 "  n.id, n.hoTen, " +
                 "  bl.tongLuongSanPham, bl.tamUng, bl.thucLanh, " +
                 "  (SELECT COALESCE(SUM(csp.soLuong * sp.donGia), 0) " +
                 "   FROM chamcongsanpham csp JOIN sanpham sp ON csp.id_sanpham = sp.id " +
                 "   WHERE csp.id_nhanvien = n.id AND MONTH(csp.ngayChamCong) = ? AND YEAR(csp.ngayChamCong) = ?) AS luongTamTinh " +
                 "FROM nhanvien n " +
                 "LEFT JOIN bangluong bl ON n.id = bl.id_nhanvien AND bl.thang = ? AND bl.nam = ? " +
                 "WHERE n.trangThai = 'Đang làm việc'";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
       
        pstmt.setInt(1, thang);
        pstmt.setInt(2, nam);
        pstmt.setInt(3, thang);
        pstmt.setInt(4, nam);
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            
            double luongSP = rs.getDouble("tongLuongSanPham");
            double tamUng = rs.getDouble("tamUng");
            double thucLanh = rs.getDouble("thucLanh");
            String trangThai;

            if (rs.getObject("tongLuongSanPham") == null) {
                trangThai = "Tạm tính";
                luongSP = rs.getDouble("luongTamTinh"); 
                tamUng = 0; 
                thucLanh = luongSP;
            } else {
                trangThai = "Đã chốt";
            }
            
            totalLuong += luongSP;
            totalTamUng += tamUng;
            totalThucLanh += thucLanh;

            row.add(rs.getInt("id"));
            row.add(rs.getString("hoTen"));
            row.add(luongSP);
            row.add(tamUng);
            row.add(thucLanh);
            row.add(trangThai);
            tableModel.addRow(row);
        }
        
        lblTongLuong.setText(String.format("Tổng Lương SP: %,.0f VNĐ", totalLuong));
        lblTongTamUng.setText(String.format("Tổng Tạm Ứng: %,.0f VNĐ", totalTamUng));
        lblTongThucLanh.setText(String.format("Tổng Thực Lãnh: %,.0f VNĐ", totalThucLanh));

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi tính lương: " + e.getMessage());
        e.printStackTrace();
    }
}
    
    private void tinhLaiLuong() {
    int thang = (int) comboThang.getSelectedItem();
    int nam = (int) comboNam.getSelectedItem();
    int confirm = JOptionPane.showConfirmDialog(this, 
        "Hành động này sẽ xóa dữ liệu lương đã chốt của tháng " + thang + "/" + nam + " và tính toán lại từ đầu.\n" +
        "Bạn có muốn tiếp tục không?", 
        "Xác nhận Tính lại Lương", 
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE);

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String sql = "DELETE FROM bangluong WHERE thang = ? AND nam = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setInt(1, thang);
        pstmt.setInt(2, nam);
        int rowsDeleted = pstmt.executeUpdate();
        JOptionPane.showMessageDialog(this, "Đã xóa " + rowsDeleted + " bản ghi lương đã chốt. Đang tính toán lại...");
        tinhLuong();

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi xóa dữ liệu lương cũ: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}
    
    private void showChiTietChamCong() {
    int selectedRow = bangLuongTable.getSelectedRow();
    if (selectedRow == -1) return;

    int id_nhanvien = (int) tableModel.getValueAt(selectedRow, 0);
    String tenNV = tableModel.getValueAt(selectedRow, 1).toString();
    int thang = (int) comboThang.getSelectedItem();
    int nam = (int) comboNam.getSelectedItem();

    JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Chi tiết chấm công của " + tenNV, true);
    dialog.setSize(600, 400);
    dialog.setLocationRelativeTo(this);
    DefaultTableModel chiTietModel = new DefaultTableModel(new String[]{"Ngày", "Tên Sản Phẩm", "Số Lượng", "Đơn Giá", "Thành Tiền"}, 0);
    JTable chiTietTable = new JTable(chiTietModel);
    
    String sql = "SELECT csp.ngayChamCong, sp.tenSanPham, csp.soLuong, sp.donGia, (csp.soLuong * sp.donGia) as thanhTien " +
                 "FROM chamcongsanpham csp " +
                 "JOIN sanpham sp ON csp.id_sanpham = sp.id " +
                 "WHERE csp.id_nhanvien = ? AND MONTH(csp.ngayChamCong) = ? AND YEAR(csp.ngayChamCong) = ? " +
                 "ORDER BY csp.ngayChamCong ASC";
                 
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, id_nhanvien);
        pstmt.setInt(2, thang);
        pstmt.setInt(3, nam);
        ResultSet rs = pstmt.executeQuery();
        while(rs.next()){
            chiTietModel.addRow(new Object[]{
                rs.getDate("ngayChamCong"),
                rs.getString("tenSanPham"),
                rs.getInt("soLuong"),
                rs.getDouble("donGia"),
                rs.getDouble("thanhTien")
            });
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
    dialog.add(new JScrollPane(chiTietTable));
    dialog.setVisible(true);
}
    
    private void chotBangLuong() {
    if (bangLuongTable.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Chưa có dữ liệu lương để chốt. Vui lòng nhấn 'Xem/Tính Lương' trước.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        return;
    }
    
    int confirm = JOptionPane.showConfirmDialog(this, 
        "Hành động này sẽ ghi đè dữ liệu lương cũ (nếu có).\nBạn có chắc chắn muốn chốt bảng lương cho tháng này không?", 
        "Xác nhận Chốt Lương", 
        JOptionPane.YES_NO_OPTION);

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    int thang = (int) comboThang.getSelectedItem();
    int nam = (int) comboNam.getSelectedItem();
    String sql = "INSERT INTO bangluong (id_nhanvien, thang, nam, tongLuongSanPham, tamUng, thucLanh, ngayTinhLuong) " +
                 "VALUES (?, ?, ?, ?, ?, ?, NOW()) " +
                 "ON DUPLICATE KEY UPDATE " +
                 "tongLuongSanPham = VALUES(tongLuongSanPham), " +
                 "thucLanh = VALUES(thucLanh), " +
                 "ngayTinhLuong = NOW()";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) { 
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int id_nhanvien = (int) tableModel.getValueAt(i, 0);
            double tongLuong = (double) tableModel.getValueAt(i, 2);
            double tamUng = (double) tableModel.getValueAt(i, 3);
            double thucLanh = (double) tableModel.getValueAt(i, 4);

            pstmt.setInt(1, id_nhanvien);
            pstmt.setInt(2, thang);
            pstmt.setInt(3, nam);
            pstmt.setDouble(4, tongLuong);
            pstmt.setDouble(5, tamUng);
            pstmt.setDouble(6, thucLanh);
            pstmt.addBatch();
        }
        pstmt.executeBatch(); 
        JOptionPane.showMessageDialog(this, "Đã chốt và lưu bảng lương thành công!");
        tinhLuong();
        
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi chốt bảng lương: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}
   
    private void xuatBaoCao() {
    if (bangLuongTable.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Không có dữ liệu để xuất.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        return;
    }
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Lưu báo cáo lương");
    fileChooser.setSelectedFile(new File("BaoCaoLuong_T" + comboThang.getSelectedItem() + "_" + comboNam.getSelectedItem() + ".csv"));

    int userSelection = fileChooser.showSaveDialog(this);
    if (userSelection == JFileChooser.APPROVE_OPTION) {
        File fileToSave = fileChooser.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(fileToSave, "UTF-8")) {
          
            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                pw.print(tableModel.getColumnName(i) + ",");
            }
            pw.println();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                for (int j = 0; j < tableModel.getColumnCount(); j++) {
                    pw.print(tableModel.getValueAt(i, j).toString() + ",");
                }
                pw.println();
            }
            
            JOptionPane.showMessageDialog(this, "Xuất báo cáo thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi xuất file: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
 
private void luuTamUng() {
    int selectedRow = bangLuongTable.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn một nhân viên để cập nhật tạm ứng.");
        return;
    }

    int id_nhanvien = (int) tableModel.getValueAt(selectedRow, 0);
    String tenNV = tableModel.getValueAt(selectedRow, 1).toString();
    double tongLuongSP = (double) tableModel.getValueAt(selectedRow, 2);   
    String tamUngStr = JOptionPane.showInputDialog(this, "Nhập số tiền tạm ứng cho " + tenNV + ":", "Cập nhật Tạm ứng", JOptionPane.PLAIN_MESSAGE);   
    if (tamUngStr != null && !tamUngStr.isEmpty()) {
        try {
            double tamUngMoi = Double.parseDouble(tamUngStr);        
            double thucLanhMoi = tongLuongSP - tamUngMoi;       
            int thang = (int) comboThang.getSelectedItem();
            int nam = (int) comboNam.getSelectedItem();
         
            String sql = "INSERT INTO bangluong (id_nhanvien, thang, nam, tongLuongSanPham, tamUng, thucLanh, ngayTinhLuong) " +
                         "VALUES (?, ?, ?, ?, ?, ?, NOW()) " +
                         "ON DUPLICATE KEY UPDATE tamUng = VALUES(tamUng), thucLanh = VALUES(thucLanh), ngayTinhLuong = NOW()";           
            try(Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {     
                pstmt.setInt(1, id_nhanvien);
                pstmt.setInt(2, thang);
                pstmt.setInt(3, nam);
                pstmt.setDouble(4, tongLuongSP); 
                pstmt.setDouble(5, tamUngMoi);
                pstmt.setDouble(6, thucLanhMoi);
                
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Cập nhật tạm ứng thành công!");
                
                tinhLuong(); 
                
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi lưu tạm ứng: " + e.getMessage());
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số tiền tạm ứng không hợp lệ.", "Lỗi Định Dạng", JOptionPane.ERROR_MESSAGE);
        }
    }
}
}
