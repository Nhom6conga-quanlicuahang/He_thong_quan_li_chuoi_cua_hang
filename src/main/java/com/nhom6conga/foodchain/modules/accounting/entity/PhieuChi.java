package com.nhom6conga.foodchain.modules.accounting.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "phieu_chi")
public class PhieuChi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_phieu_chi")
    private Long maPhieuChi;

    @Column(name = "so_phieu_chi", nullable = false, unique = true, length = 50)
    private String soPhieuChi;

    @Column(name = "ma_cua_hang", nullable = false)
    private Long maCuaHang;

    @Column(name = "ma_nguoi_lap", nullable = false)
    private Long maNguoiLap;

    @Column(name = "loai_chi", nullable = false)
    private String loaiChi;

    @Column(name = "so_tien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Column(name = "phuong_thuc", nullable = false)
    private String phuongThuc;

    @Column(name = "ngay_chi", nullable = false, insertable = false, updatable = false)
    private LocalDateTime ngayChi;

    @Column(name = "noi_dung", length = 500)
    private String noiDung;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai = "CHO_DUYET";

    public PhieuChi() {
    }

    public Long getMaPhieuChi() {
        return maPhieuChi;
    }

    public String getSoPhieuChi() {
        return soPhieuChi;
    }

    public void setSoPhieuChi(String soPhieuChi) {
        this.soPhieuChi = soPhieuChi;
    }

    public Long getMaCuaHang() {
        return maCuaHang;
    }

    public void setMaCuaHang(Long maCuaHang) {
        this.maCuaHang = maCuaHang;
    }

    public Long getMaNguoiLap() {
        return maNguoiLap;
    }

    public void setMaNguoiLap(Long maNguoiLap) {
        this.maNguoiLap = maNguoiLap;
    }

    public String getLoaiChi() {
        return loaiChi;
    }

    public void setLoaiChi(String loaiChi) {
        this.loaiChi = loaiChi;
    }

    public BigDecimal getSoTien() {
        return soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public String getPhuongThuc() {
        return phuongThuc;
    }

    public void setPhuongThuc(String phuongThuc) {
        this.phuongThuc = phuongThuc;
    }

    public LocalDateTime getNgayChi() {
        return ngayChi;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}