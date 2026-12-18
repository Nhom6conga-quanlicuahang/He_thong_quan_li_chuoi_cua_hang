package com.nhom6conga.foodchain.modules.accounting.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "cong_no_ncc")
public class CongNoNcc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_cong_no")
    private Long maCongNo;

    @Column(name = "ma_nha_cung_cap", nullable = false)
    private Long maNhaCungCap;

    @Column(name = "ma_phieu_nhap", nullable = false, unique = true)
    private Long maPhieuNhap;

    @Column(name = "tong_phai_tra", nullable = false, precision = 18, scale = 2)
    private BigDecimal tongPhaiTra;

    @Column(name = "da_thanh_toan", nullable = false, precision = 18, scale = 2)
    private BigDecimal daThanhToan = BigDecimal.ZERO;

    @Column(name = "con_phai_tra", nullable = false, precision = 18, scale = 2)
    private BigDecimal conPhaiTra;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai = "CHUA_THANH_TOAN";

    public CongNoNcc() {
    }

    public Long getMaCongNo() {
        return maCongNo;
    }

    public Long getMaNhaCungCap() {
        return maNhaCungCap;
    }

    public void setMaNhaCungCap(Long maNhaCungCap) {
        this.maNhaCungCap = maNhaCungCap;
    }

    public Long getMaPhieuNhap() {
        return maPhieuNhap;
    }

    public void setMaPhieuNhap(Long maPhieuNhap) {
        this.maPhieuNhap = maPhieuNhap;
    }

    public BigDecimal getTongPhaiTra() {
        return tongPhaiTra;
    }

    public void setTongPhaiTra(BigDecimal tongPhaiTra) {
        this.tongPhaiTra = tongPhaiTra;
    }

    public BigDecimal getDaThanhToan() {
        return daThanhToan;
    }

    public void setDaThanhToan(BigDecimal daThanhToan) {
        this.daThanhToan = daThanhToan;
    }

    public BigDecimal getConPhaiTra() {
        return conPhaiTra;
    }

    public void setConPhaiTra(BigDecimal conPhaiTra) {
        this.conPhaiTra = conPhaiTra;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}