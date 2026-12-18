package com.nhom6conga.foodchain.modules.cashier.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ct_hoa_don")
public class CtHoaDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_ct_hoa_don")
    private Long maCtHoaDon;

    @Column(name = "ma_hoa_don", nullable = false)
    private Long maHoaDon;

    @Column(name = "ma_san_pham", nullable = false)
    private Long maSanPham;

    @Column(name = "ma_lo_hang")
    private Long maLoHang;

    @Column(name = "ten_san_pham_luc_ban", nullable = false, length = 180)
    private String tenSanPhamLucBan;

    @Column(name = "don_vi_luc_ban", nullable = false, length = 80)
    private String donViLucBan;

    @Column(name = "so_luong", nullable = false, precision = 18, scale = 3)
    private BigDecimal soLuong;

    @Column(name = "don_gia", nullable = false, precision = 18, scale = 2)
    private BigDecimal donGia;

    @Column(name = "tien_giam", nullable = false, precision = 18, scale = 2)
    private BigDecimal tienGiam = BigDecimal.ZERO;

    @Column(name = "thanh_tien", nullable = false, precision = 18, scale = 2)
    private BigDecimal thanhTien;

    public Long getMaCtHoaDon() { return maCtHoaDon; }
    public void setMaCtHoaDon(Long maCtHoaDon) { this.maCtHoaDon = maCtHoaDon; }
    public Long getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(Long maHoaDon) { this.maHoaDon = maHoaDon; }
    public Long getMaSanPham() { return maSanPham; }
    public void setMaSanPham(Long maSanPham) { this.maSanPham = maSanPham; }
    public Long getMaLoHang() { return maLoHang; }
    public void setMaLoHang(Long maLoHang) { this.maLoHang = maLoHang; }
    public String getTenSanPhamLucBan() { return tenSanPhamLucBan; }
    public void setTenSanPhamLucBan(String tenSanPhamLucBan) { this.tenSanPhamLucBan = tenSanPhamLucBan; }
    public String getDonViLucBan() { return donViLucBan; }
    public void setDonViLucBan(String donViLucBan) { this.donViLucBan = donViLucBan; }
    public BigDecimal getSoLuong() { return soLuong; }
    public void setSoLuong(BigDecimal soLuong) { this.soLuong = soLuong; }
    public BigDecimal getDonGia() { return donGia; }
    public void setDonGia(BigDecimal donGia) { this.donGia = donGia; }
    public BigDecimal getTienGiam() { return tienGiam; }
    public void setTienGiam(BigDecimal tienGiam) { this.tienGiam = tienGiam; }
    public BigDecimal getThanhTien() { return thanhTien; }
    public void setThanhTien(BigDecimal thanhTien) { this.thanhTien = thanhTien; }
}
