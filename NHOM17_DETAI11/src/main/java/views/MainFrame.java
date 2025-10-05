/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package views;

import javax.swing.*;
import java.awt.*;
import utils.AppManager;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("Phần mềm Quản lý Lương Công ty May");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        JTabbedPane tabbedPane = new JTabbedPane();
     
        AppManager.nhanVienPanel = new NhanVienPanel();
        AppManager.sanPhamPanel = new SanPhamPanel();
        AppManager.chamCongPanel = new ChamCongPanel();
      
        tabbedPane.addTab("Quản lý Nhân viên", AppManager.nhanVienPanel);
        tabbedPane.addTab("Quản lý Sản phẩm", AppManager.sanPhamPanel);
        tabbedPane.addTab("Chấm công Sản phẩm", AppManager.chamCongPanel);
        tabbedPane.addTab("Bảng kê Lương", new BangLuongPanel());

        Font tabFont = new Font("Segoe UI", Font.BOLD, 14);
        tabbedPane.setFont(tabFont);
        
        add(tabbedPane);
    }
}
