/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package views;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import javax.swing.table.DefaultTableCellRenderer;
import utils.DBConnection;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import java.time.LocalDate;
import java.util.Vector;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import utils.AppManager;

public class NhanVienPanel extends JPanel {
    private JTable nhanVienTable;
    private DefaultTableModel tableModel;
    private JButton addButton, editButton, deleteButton, clearButton;
    private JTextField txtHoTen, txtSDT, txtDiaChi;
    private JComboBox<String> comboGioiTinh;
    private JComboBox<String> comboTrangThai;
    private DatePicker datePickerNgaySinh; 
    private DatePicker datePickerNgayVaoLam;
    private JTextField txtSearch;
    private JButton searchButton;

    public NhanVienPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        initTable();
        JScrollPane scrollPane = new JScrollPane(nhanVienTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel eastPanel = new JPanel(new BorderLayout(10, 10));
        eastPanel.setPreferredSize(new Dimension(350, 0));
        
        eastPanel.add(createFormPanel(), BorderLayout.NORTH);
        eastPanel.add(createButtonPanel(), BorderLayout.CENTER);
        
        add(eastPanel, BorderLayout.EAST);
        add(createSearchPanel(), BorderLayout.NORTH);

        loadData();

        addButton.addActionListener(this::addNhanVien);
        editButton.addActionListener(this::editNhanVien);
        deleteButton.addActionListener(this::deleteNhanVien);
        clearButton.addActionListener(e -> clearForm());
        searchButton.addActionListener(e -> searchNhanVien());
        
        nhanVienTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && nhanVienTable.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });
    }

    private void initTable() {
        tableModel = new DefaultTableModel();
        tableModel.addColumn("ID");
        tableModel.addColumn("Họ Tên");
        tableModel.addColumn("Ngày Sinh");
        tableModel.addColumn("Giới Tính");
        tableModel.addColumn("SĐT");
        tableModel.addColumn("Địa Chỉ");
        tableModel.addColumn("Ngày Vào Làm");
        tableModel.addColumn("Trạng Thái");
        nhanVienTable = new JTable(tableModel);
        nhanVienTable.setDefaultRenderer(Object.class, new StatusCellRenderer());
    }
    
    class StatusCellRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        String trangThai = table.getValueAt(row, 7).toString();
        if ("Nghỉ việc".equals(trangThai)) {
            c.setBackground(new Color(230, 230, 230)); 
            c.setForeground(Color.GRAY);
            c.setFont(new Font(c.getFont().getName(), Font.ITALIC, c.getFont().getSize()));
        } else { 
            c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            c.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
            c.setFont(new Font(c.getFont().getName(), Font.PLAIN, c.getFont().getSize()));
        }
        
        return c;
    }
}
    
    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSearch = new JTextField(30);
        searchButton = new JButton("Tìm kiếm theo Tên");
        searchPanel.add(new JLabel("Tìm kiếm:"));
        searchPanel.add(txtSearch);
        searchPanel.add(searchButton);
        return searchPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin nhân viên"));
        
        txtHoTen = new JTextField();
        txtSDT = new JTextField();
        txtDiaChi = new JTextField();
        DatePickerSettings dateSettings = new DatePickerSettings();
        dateSettings.setFormatForDatesCommonEra("yyyy-MM-dd");
        dateSettings.setAllowKeyboardEditing(false);
        datePickerNgaySinh = new DatePicker(dateSettings.copySettings());
        datePickerNgayVaoLam = new DatePicker(dateSettings.copySettings());

        comboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        comboTrangThai = new JComboBox<>(new String[]{"Đang làm việc", "Nghỉ việc"});

        formPanel.add(new JLabel("Họ Tên:"));
        formPanel.add(txtHoTen);
        formPanel.add(new JLabel("Ngày Sinh:"));
        formPanel.add(datePickerNgaySinh);
        formPanel.add(new JLabel("Giới Tính:"));
        formPanel.add(comboGioiTinh);
        formPanel.add(new JLabel("Số Điện Thoại:"));
        formPanel.add(txtSDT);
        formPanel.add(new JLabel("Địa Chỉ:"));
        formPanel.add(txtDiaChi);
        formPanel.add(new JLabel("Ngày Vào Làm:"));
        formPanel.add(datePickerNgayVaoLam);
        formPanel.add(new JLabel("Trạng Thái:"));
        formPanel.add(comboTrangThai); 
        
        return formPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        addButton = new JButton("Thêm");
        editButton = new JButton("Sửa");
        deleteButton = new JButton("Xóa");
        clearButton = new JButton("Làm mới Form");
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        return buttonPanel;
    }

    private void loadData() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM nhanvien";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Vector<Object> row = createRowVector(rs);
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private Vector<Object> createRowVector(ResultSet rs) throws SQLException {
        Vector<Object> row = new Vector<>();
        row.add(rs.getInt("id"));
        row.add(rs.getString("hoTen"));
        row.add(rs.getDate("ngaySinh"));
        row.add(rs.getString("gioiTinh"));
        row.add(rs.getString("soDienThoai"));
        row.add(rs.getString("diaChi"));
        row.add(rs.getDate("ngayVaoLam"));
        row.add(rs.getString("trangThai"));
        return row;
    }
  
    private void fillFormFromSelectedRow() {
        int selectedRow = nhanVienTable.getSelectedRow();
        txtHoTen.setText(tableModel.getValueAt(selectedRow, 1).toString());
        Date ngaySinhSql = (Date) tableModel.getValueAt(selectedRow, 2);
        if (ngaySinhSql != null) {
            datePickerNgaySinh.setDate(ngaySinhSql.toLocalDate());
        }
        comboGioiTinh.setSelectedItem(tableModel.getValueAt(selectedRow, 3).toString());
        txtSDT.setText(tableModel.getValueAt(selectedRow, 4) != null ? tableModel.getValueAt(selectedRow, 4).toString() : "");
        txtDiaChi.setText(tableModel.getValueAt(selectedRow, 5) != null ? tableModel.getValueAt(selectedRow, 5).toString() : "");
        Date ngayVaoLamSql = (Date) tableModel.getValueAt(selectedRow, 6);
        if(ngayVaoLamSql != null) {
            datePickerNgayVaoLam.setDate(ngayVaoLamSql.toLocalDate());
        }
        comboTrangThai.setSelectedItem(tableModel.getValueAt(selectedRow, 7).toString());
    }

    private void clearForm() {
        txtHoTen.setText("");
        datePickerNgaySinh.clear();
        comboGioiTinh.setSelectedIndex(0); 
        txtSDT.setText("");
        txtDiaChi.setText("");
        datePickerNgayVaoLam.clear();
        comboTrangThai.setSelectedIndex(0); 
        nhanVienTable.clearSelection();
    }
    
    private void addNhanVien(ActionEvent e) {
        if (!validateInput()) {
        return; 
    }
        if (txtHoTen.getText().isEmpty() || datePickerNgaySinh.getDate() == null || datePickerNgayVaoLam.getDate() == null) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Họ tên, Ngày sinh và Ngày vào làm.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
        return;
        }
        String sql = "INSERT INTO nhanvien (hoTen, ngaySinh, gioiTinh, soDienThoai, diaChi, ngayVaoLam, trangThai) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) return; 
            setPreparedStatement(pstmt);
            pstmt.executeUpdate();
            loadData();
            AppManager.chamCongPanel.loadNhanVienComboBox(); 
            JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công!");
            clearForm();
        } catch (IllegalArgumentException iae) {
        JOptionPane.showMessageDialog(this, "Định dạng ngày không hợp lệ. Vui lòng nhập theo dạng YYYY-MM-DD.", "Lỗi Định Dạng", JOptionPane.ERROR_MESSAGE);
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Lỗi SQL khi thêm nhân viên: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Đã xảy ra lỗi không xác định: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
}

    private void editNhanVien(ActionEvent e) {
        int selectedRow = nhanVienTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một nhân viên để sửa.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateInput()) {
        return; 
    }
        if (txtHoTen.getText().isEmpty() || datePickerNgaySinh.getDate() == null || datePickerNgayVaoLam.getDate() == null) {
        JOptionPane.showMessageDialog(this, "Họ tên, Ngày sinh và Ngày vào làm không được để trống.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
        return;
        }
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String sql = "UPDATE nhanvien SET hoTen=?, ngaySinh=?, gioiTinh=?, soDienThoai=?, diaChi=?, ngayVaoLam=?, trangThai=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) return; 
            setPreparedStatement(pstmt);
            pstmt.setInt(8, id);
            pstmt.executeUpdate();
            loadData();
            AppManager.chamCongPanel.loadNhanVienComboBox();
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateInput() {
    if (txtHoTen.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Họ tên không được để trống.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
        txtHoTen.requestFocus(); // Focus vào ô bị lỗi
        return false;
    }
  
    if (datePickerNgaySinh.getDate() == null) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn ngày sinh.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
        datePickerNgaySinh.requestFocus();
        return false;
    }

    if (datePickerNgayVaoLam.getDate() == null) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn ngày vào làm.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
        datePickerNgayVaoLam.requestFocus();
        return false;
    }
    
    if (datePickerNgayVaoLam.getDate().isBefore(datePickerNgaySinh.getDate())) {
        JOptionPane.showMessageDialog(this, "Ngày vào làm phải sau ngày sinh.", "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
        return false;
    }

    String sdt = txtSDT.getText().trim();
    if (!sdt.isEmpty() && !sdt.matches("\\d+")) { 
        JOptionPane.showMessageDialog(this, "Số điện thoại chỉ được chứa ký tự số.", "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
        txtSDT.requestFocus();
        return false;
    }

    return true; 
}

    private void deleteNhanVien(ActionEvent e) {
        int selectedRow = nhanVienTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một nhân viên để xóa.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            String sql = "DELETE FROM nhanvien WHERE id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                if (conn == null) return; 
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
                loadData();
                AppManager.chamCongPanel.loadNhanVienComboBox();
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                clearForm();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi xóa: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void searchNhanVien() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM nhanvien WHERE hoTen LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) return; 
            pstmt.setString(1, "%" + txtSearch.getText() + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                tableModel.addRow(createRowVector(rs));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tìm kiếm: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setPreparedStatement(PreparedStatement pstmt) throws SQLException {
        pstmt.setString(1, txtHoTen.getText());
        if (datePickerNgaySinh.getDate() != null) {
            pstmt.setDate(2, Date.valueOf(datePickerNgaySinh.getDate()));
        } else {
            pstmt.setNull(2, Types.DATE);
        }
       
        pstmt.setString(3, (String) comboGioiTinh.getSelectedItem());
        pstmt.setString(4, txtSDT.getText());
        pstmt.setString(5, txtDiaChi.getText());
        if (datePickerNgayVaoLam.getDate() != null) {
            pstmt.setDate(6, Date.valueOf(datePickerNgayVaoLam.getDate()));
        } else {
            pstmt.setNull(6, Types.DATE);
        }
        
        pstmt.setString(7, (String) comboTrangThai.getSelectedItem());
    }
}
