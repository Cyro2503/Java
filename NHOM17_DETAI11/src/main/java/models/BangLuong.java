/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package models;

import java.time.LocalDate;

public class BangLuong {
    private int id;
    private int id_nhanvien;
    private int thang;
    private int nam;
    private double tongLuongSanPham;
    private double tamUng;
    private double thucLanh;
    private LocalDate ngayTinhLuong;
   
    private String tenNhanVien;

    public BangLuong() {
    }

    public BangLuong(int id, int id_nhanvien, int thang, int nam, double tongLuongSanPham, double tamUng, double thucLanh, LocalDate ngayTinhLuong) {
        this.id = id;
        this.id_nhanvien = id_nhanvien;
        this.thang = thang;
        this.nam = nam;
        this.tongLuongSanPham = tongLuongSanPham;
        this.tamUng = tamUng;
        this.thucLanh = thucLanh;
        this.ngayTinhLuong = ngayTinhLuong;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId_nhanvien() {
        return id_nhanvien;
    }

    public void setId_nhanvien(int id_nhanvien) {
        this.id_nhanvien = id_nhanvien;
    }

    public int getThang() {
        return thang;
    }

    public void setThang(int thang) {
        this.thang = thang;
    }

    public int getNam() {
        return nam;
    }

    public void setNam(int nam) {
        this.nam = nam;
    }

    public double getTongLuongSanPham() {
        return tongLuongSanPham;
    }

    public void setTongLuongSanPham(double tongLuongSanPham) {
        this.tongLuongSanPham = tongLuongSanPham;
    }

    public double getTamUng() {
        return tamUng;
    }

    public void setTamUng(double tamUng) {
        this.tamUng = tamUng;
    }

    public double getThucLanh() {
        return thucLanh;
    }

    public void setThucLanh(double thucLanh) {
        this.thucLanh = thucLanh;
    }

    public LocalDate getNgayTinhLuong() {
        return ngayTinhLuong;
    }

    public void setNgayTinhLuong(LocalDate ngayTinhLuong) {
        this.ngayTinhLuong = ngayTinhLuong;
    }

    public String getTenNhanVien() {
        return tenNhanVien;
    }

    public void setTenNhanVien(String tenNhanVien) {
        this.tenNhanVien = tenNhanVien;
    }
}
