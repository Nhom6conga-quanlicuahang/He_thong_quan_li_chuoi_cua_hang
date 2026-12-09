package com.nhom6conga.foodchain.modules.warehouse.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ct_phieu_xuat")
public class CtPhieuXuat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_ct_xuat")
    private Long maCtXuat;

    @Column(name = "ma_phieu_xuat", nullable = false)
    private Long maPhieuXuat;

    @Column(name = "ma_san_pham", nullable = false)
    private Long maSanPham;

    @Column(name = "ma_lo_hang")
    private Long maLoHang;

    @Column(name = "so_luong", nullable = false)
    private BigDecimal soLuong;

    public CtPhieuXuat() {
    }

    public Long getMaCtXuat() {
        return maCtXuat;
    }

    public Long getMaPhieuXuat() {
        return maPhieuXuat;
    }

    public void setMaPhieuXuat(Long maPhieuXuat) {
        this.maPhieuXuat = maPhieuXuat;
    }

    public Long getMaSanPham() {
        return maSanPham;
    }

    public void setMaSanPham(Long maSanPham) {
        this.maSanPham = maSanPham;
    }

    public Long getMaLoHang() {
        return maLoHang;
    }

    public void setMaLoHang(Long maLoHang) {
        this.maLoHang = maLoHang;
    }

    public BigDecimal getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(BigDecimal soLuong) {
        this.soLuong = soLuong;
    }
}
