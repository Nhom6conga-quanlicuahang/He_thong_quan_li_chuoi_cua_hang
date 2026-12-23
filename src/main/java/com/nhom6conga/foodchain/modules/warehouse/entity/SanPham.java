package com.nhom6conga.foodchain.modules.warehouse.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "san_pham")
public class SanPham {

    @Id
    @Column(name = "ma_san_pham")
    private Long maSanPham;

    @Column(name = "ma_vach", length = 80)
    private String maVach;

    @Column(name = "ten_san_pham")
    private String tenSanPham;

    @Column(name = "gia_ban")
    private BigDecimal giaBan;

    @Column(name = "muc_ton_toi_thieu")
    private BigDecimal mucTonToiThieu;

    @Column(name = "trang_thai")
    private String trangThai;

    @Column(name = "quan_ly_lo")
    private Boolean quanLyLo;

    @Column(name = "theo_doi_han_su_dung")
    private Boolean theoDoiHanSuDung;

    public SanPham() {
    }

    public Long getMaSanPham() {
        return maSanPham;
    }

    public void setMaSanPham(Long maSanPham) {
        this.maSanPham = maSanPham;
    }

    public String getTenSanPham() {
        return tenSanPham;
    }

    public void setTenSanPham(String tenSanPham) {
        this.tenSanPham = tenSanPham;
    }

    public BigDecimal getGiaBan() { return giaBan; }

    public void setGiaBan(BigDecimal giaBan) { this.giaBan = giaBan; }

    public BigDecimal getMucTonToiThieu() {
        return mucTonToiThieu;
    }

    public void setMucTonToiThieu(BigDecimal mucTonToiThieu) {
        this.mucTonToiThieu = mucTonToiThieu;
    }

    public String getTrangThai() {
    return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
    public Boolean getQuanLyLo() {
    return quanLyLo;
    }

    public void setQuanLyLo(Boolean quanLyLo) {
        this.quanLyLo = quanLyLo;
    }

    public Boolean getTheoDoiHanSuDung() {
        return theoDoiHanSuDung;
    }

    public void setTheoDoiHanSuDung(Boolean theoDoiHanSuDung) {
        this.theoDoiHanSuDung = theoDoiHanSuDung;
    }

    public String getMaVach() {
    return maVach;
    }

    public void setMaVach(String maVach) {
        this.maVach = maVach;
    }
}
