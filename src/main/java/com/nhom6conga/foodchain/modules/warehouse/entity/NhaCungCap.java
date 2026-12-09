package com.nhom6conga.foodchain.modules.warehouse.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "nha_cung_cap")
public class NhaCungCap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_nha_cung_cap")
    private Long maNhaCungCap;

    @Column(name = "ma_ncc_code", nullable = false, unique = true, length = 30)
    private String maNccCode;

    @Column(name = "ten_nha_cung_cap", nullable = false, length = 180)
    private String tenNhaCungCap;

    @Column(name = "ma_so_thue", length = 30)
    private String maSoThue;

    @Column(name = "nguoi_lien_he", length = 120)
    private String nguoiLienHe;

    @Column(name = "so_dien_thoai", length = 20)
    private String soDienThoai;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "dia_chi", length = 255)
    private String diaChi;

    @Column(name = "so_tai_khoan", length = 50)
    private String soTaiKhoan;

    @Column(name = "ten_ngan_hang", length = 120)
    private String tenNganHang;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    @Column(name = "tao_luc", insertable = false, updatable = false)
    private LocalDateTime taoLuc;

    public NhaCungCap() {
    }

    public Long getMaNhaCungCap() {
        return maNhaCungCap;
    }

    public String getMaNccCode() {
        return maNccCode;
    }

    public void setMaNccCode(String maNccCode) {
        this.maNccCode = maNccCode;
    }

    public String getTenNhaCungCap() {
        return tenNhaCungCap;
    }

    public void setTenNhaCungCap(String tenNhaCungCap) {
        this.tenNhaCungCap = tenNhaCungCap;
    }

    public String getMaSoThue() {
        return maSoThue;
    }

    public void setMaSoThue(String maSoThue) {
        this.maSoThue = maSoThue;
    }

    public String getNguoiLienHe() {
        return nguoiLienHe;
    }

    public void setNguoiLienHe(String nguoiLienHe) {
        this.nguoiLienHe = nguoiLienHe;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public String getSoTaiKhoan() {
        return soTaiKhoan;
    }

    public void setSoTaiKhoan(String soTaiKhoan) {
        this.soTaiKhoan = soTaiKhoan;
    }

    public String getTenNganHang() {
        return tenNganHang;
    }

    public void setTenNganHang(String tenNganHang) {
        this.tenNganHang = tenNganHang;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getTaoLuc() {
        return taoLuc;
    }
}
