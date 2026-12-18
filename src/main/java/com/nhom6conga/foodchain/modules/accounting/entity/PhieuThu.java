package com.nhom6conga.foodchain.modules.accounting.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "phieu_thu")
public class PhieuThu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_phieu_thu")
    private Long maPhieuThu;

    @Column(name = "so_phieu_thu", nullable = false, unique = true, length = 50)
    private String soPhieuThu;

    @Column(name = "ma_cua_hang", nullable = false)
    private Long maCuaHang;

    @Column(name = "ma_hoa_don")
    private Long maHoaDon;

    @Column(name = "ma_nguoi_lap", nullable = false)
    private Long maNguoiLap;

    @Column(name = "so_tien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Column(name = "ngay_thu", nullable = false, insertable = false, updatable = false)
    private LocalDateTime ngayThu;

    @Column(name = "noi_dung", length = 500)
    private String noiDung;

    public PhieuThu() {
    }

    public Long getMaPhieuThu() {
        return maPhieuThu;
    }

    public String getSoPhieuThu() {
        return soPhieuThu;
    }

    public void setSoPhieuThu(String soPhieuThu) {
        this.soPhieuThu = soPhieuThu;
    }

    public Long getMaCuaHang() {
        return maCuaHang;
    }

    public void setMaCuaHang(Long maCuaHang) {
        this.maCuaHang = maCuaHang;
    }

    public Long getMaHoaDon() {
        return maHoaDon;
    }

    public void setMaHoaDon(Long maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public Long getMaNguoiLap() {
        return maNguoiLap;
    }

    public void setMaNguoiLap(Long maNguoiLap) {
        this.maNguoiLap = maNguoiLap;
    }

    public BigDecimal getSoTien() {
        return soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public LocalDateTime getNgayThu() {
        return ngayThu;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }
}