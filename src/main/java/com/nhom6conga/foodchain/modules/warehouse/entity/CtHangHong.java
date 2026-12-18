package com.nhom6conga.foodchain.modules.warehouse.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ct_hang_hong")
public class CtHangHong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_ct_hang_hong")
    private Long maCtHangHong;

    @Column(name = "ma_hang_hong", nullable = false)
    private Long maHangHong;

    @Column(name = "ma_san_pham", nullable = false)
    private Long maSanPham;

    @Column(name = "ma_lo_hang")
    private Long maLoHang;

    @Column(name = "so_luong", nullable = false, precision = 18, scale = 3)
    private BigDecimal soLuong;

    public Long getMaCtHangHong() {
        return maCtHangHong;
    }

    public void setMaCtHangHong(Long maCtHangHong) {
        this.maCtHangHong = maCtHangHong;
    }

    public Long getMaHangHong() {
        return maHangHong;
    }

    public void setMaHangHong(Long maHangHong) {
        this.maHangHong = maHangHong;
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
