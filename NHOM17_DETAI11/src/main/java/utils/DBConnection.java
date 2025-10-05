package utils;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/db_quanlyluong";
    private static final String USER = "root";
    private static final String PASSWORD = "123456"; 

    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            if (conn != null) {
                System.out.println("Kết nối CSDL thành công!"); 
                return conn;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Không thể kết nối đến cơ sở dữ liệu!\nLỗi: " + e.getMessage(), 
                "Lỗi Kết Nối CSDL", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        return null; 
    }
}
