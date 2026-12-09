package com.nhom6conga.foodchain.modules.warehouse.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bien_dong_ton_kho")
public class BienDongTonKho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_bien_dong")
    private Long maBienDong;

    @Column(name = "ma_kho", nullable = false)
    private Long maKho;

    @Column(name = "ma_san_pham", nullable = false)
    private Long maSanPham;

    @Column(name = "ma_lo_hang")
    private Long maLoHang;

    @Column(name = "loai_bien_dong", nullable = false)
    private String loaiBienDong;
    public String getLoaiBienDong() {
        return loaiBienDong;
    }

    public LocalDateTime getThoiDiem() {
        return thoiDiem;
    }

    @Column(name = "so_luong_thay_doi", nullable = false)
    private BigDecimal soLuongThayDoi;

    @Column(name = "ton_sau", nullable = false)
    private BigDecimal tonSau;

    @Column(name = "loai_chung_tu", nullable = false)
    private String loaiChungTu;

    @Column(name = "ma_chung_tu", nullable = false)
    private String maChungTu;

    @Column(name = "thoi_diem", insertable = false, updatable = false)
    private LocalDateTime thoiDiem;

    public Long getMaBienDong() {
        return maBienDong;
    }

    public void setMaKho(Long maKho) {
        this.maKho = maKho;
    }

    public void setMaSanPham(Long maSanPham) {
        this.maSanPham = maSanPham;
    }

    public void setMaLoHang(Long maLoHang) {
        this.maLoHang = maLoHang;
    }

    public void setLoaiBienDong(String loaiBienDong) {
        this.loaiBienDong = loaiBienDong;
    }

    public void setSoLuongThayDoi(BigDecimal soLuongThayDoi) {
        this.soLuongThayDoi = soLuongThayDoi;
    }

    public void setTonSau(BigDecimal tonSau) {
        this.tonSau = tonSau;
    }

    public void setLoaiChungTu(String loaiChungTu) {
        this.loaiChungTu = loaiChungTu;
    }

    public void setMaChungTu(String maChungTu) {
        this.maChungTu = maChungTu;
    }

    public Long getMaSanPham() {
    return maSanPham;
    }

    public Long getMaLoHang() {
        return maLoHang;
    }

    public BigDecimal getSoLuongThayDoi() {
        return soLuongThayDoi;
    }

    public BigDecimal getTonSau() {
        return tonSau;
    }

    public String getLoaiChungTu() {
        return loaiChungTu;
    }

    public String getMaChungTu() {
        return maChungTu;
    }
}
