package com.nhom6conga.foodchain.modules.admin.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tai_khoan")
public class TaiKhoan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_tai_khoan")
    private Long maTaiKhoan;

    @Column(name = "ten_dang_nhap", nullable = false, unique = true)
    private String tenDangNhap;

    @Column(name = "mat_khau_hash", nullable = false)
    private String matKhauHash;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;
    @Column(name = "ma_nhan_vien")
    private Long maNhanVien;

    @Column(name = "ma_khach_hang")
    private Long maKhachHang;

    protected TaiKhoan() {
    }

    public Long getMaTaiKhoan() {
        return maTaiKhoan;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public String getMatKhauHash() {
        return matKhauHash;
    }

    public String getTrangThai() {
        return trangThai;
    }

      public Long getmaNhanVien() {
        return maNhanVien;
    }
      public Long getmaKhachHang() {
        return maKhachHang;
    }

    public void setTrangThai(String trangThai) {
    this.trangThai = trangThai;
    }
    public void setMatKhauHash(String matKhauHash) {
    this.matKhauHash = matKhauHash;
    }
    public void setmaNhanVien(Long maNhanVien) {
    this.maNhanVien = maNhanVien;
    }
    public void setmaKhachHang(Long maKhachHang) {
    this.maKhachHang = maKhachHang;
    }
    public void setTenDangNhap(String tenDangNhap) {
    this.tenDangNhap = tenDangNhap;
    }

    public TaiKhoan(
        String tenDangNhap,
        String matKhauHash,
        String trangThai,
        Long maNhanVien,
        Long maKhachHang) {
    this.tenDangNhap = tenDangNhap;
    this.matKhauHash = matKhauHash;
    this.trangThai = trangThai;
    this.maNhanVien = maNhanVien;
    this.maKhachHang = maKhachHang;
}
}