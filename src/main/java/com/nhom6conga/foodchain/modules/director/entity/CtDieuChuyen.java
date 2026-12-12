package com.nhom6conga.foodchain.modules.director.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ct_dieu_chuyen")
public class CtDieuChuyen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_ct_dieu_chuyen")
    private Long maCtDieuChuyen;

    @Column(name = "ma_dieu_chuyen", nullable = false)
    private Long maDieuChuyen;

    // FK tới san_pham và lo_hang; không khai báo Entity trùng module warehouse.
    @Column(name = "ma_san_pham", nullable = false)
    private Long maSanPham;

    @Column(name = "ma_lo_hang")
    private Long maLoHang;

    @Column(name = "so_luong_xuat", nullable = false, precision = 18, scale = 3)
    private BigDecimal soLuongXuat;

    @Column(name = "so_luong_nhan", precision = 18, scale = 3)
    private BigDecimal soLuongNhan;

    @Column(name = "ly_do_chenh_lech", length = 500)
    private String lyDoChenhLech;

    protected CtDieuChuyen() {}

    public Long getMaCtDieuChuyen() { return maCtDieuChuyen; }
    public Long getMaDieuChuyen() { return maDieuChuyen; }
    public void setMaDieuChuyen(Long value) { this.maDieuChuyen = value; }
    public Long getMaSanPham() { return maSanPham; }
    public void setMaSanPham(Long value) { this.maSanPham = value; }
    public Long getMaLoHang() { return maLoHang; }
    public void setMaLoHang(Long value) { this.maLoHang = value; }
    public BigDecimal getSoLuongXuat() { return soLuongXuat; }
    public void setSoLuongXuat(BigDecimal value) { this.soLuongXuat = value; }
    public BigDecimal getSoLuongNhan() { return soLuongNhan; }
    public void setSoLuongNhan(BigDecimal value) { this.soLuongNhan = value; }
    public String getLyDoChenhLech() { return lyDoChenhLech; }
    public void setLyDoChenhLech(String value) { this.lyDoChenhLech = value; }
}
