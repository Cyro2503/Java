CREATE DATABASE IF NOT EXISTS db_quanlyluong CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_quanlyluong;
CREATE TABLE nhanvien (
    id INT AUTO_INCREMENT PRIMARY KEY,
    hoTen VARCHAR(100) NOT NULL,
    ngaySinh DATE,
    gioiTinh VARCHAR(10),
    soDienThoai VARCHAR(15),
    diaChi TEXT,
    ngayVaoLam DATE NOT NULL,
    trangThai VARCHAR(50) DEFAULT 'Đang làm việc'
);

CREATE TABLE sanpham (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tenSanPham VARCHAR(150) NOT NULL UNIQUE,
    donGia DECIMAL(10, 2) NOT NULL
);
CREATE TABLE chamcongsanpham (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_nhanvien INT,
    id_sanpham INT,
    soLuong INT NOT NULL,
    ngayChamCong DATE NOT NULL,
    FOREIGN KEY (id_nhanvien) REFERENCES nhanvien(id) ON DELETE CASCADE,
    FOREIGN KEY (id_sanpham) REFERENCES sanpham(id) ON DELETE CASCADE
);
CREATE TABLE bangluong (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_nhanvien INT,
    thang INT NOT NULL,
    nam INT NOT NULL,
    tongLuongSanPham DECIMAL(15, 2),
    tamUng DECIMAL(15, 2) DEFAULT 0,
    thucLanh DECIMAL(15, 2),
    ngayTinhLuong DATE,
    FOREIGN KEY (id_nhanvien) REFERENCES nhanvien(id) ON DELETE CASCADE,
    UNIQUE KEY (id_nhanvien, thang, nam)
);

CREATE TABLE taikhoan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) DEFAULT 'admin'
);

INSERT INTO taikhoan (username, password) VALUES ('admin', 'admin123');