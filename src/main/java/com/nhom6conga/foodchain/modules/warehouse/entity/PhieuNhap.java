package com.nhom6conga.foodchain.modules.warehouse.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "phieu_nhap")
public class PhieuNhap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_phieu_nhap")
    private Long maPhieuNhap;

    @Column(name = "ma_kho", nullable = false)
    private Long maKho;

    @Column(name = "ma_nha_cung_cap")
    private Long maNhaCungCap;

    @Column(name = "ma_nhan_vien", nullable = false)
    private Long maNhanVien;

    @Column(name = "loai_nhap", nullable = false)
    private String loaiNhap;

    @Column(name = "so_chung_tu", nullable = false, unique = true)
    private String soChungTu;

    @Column(name = "ngay_nhap", insertable = false, updatable = false)
    private LocalDateTime ngayNhap;

    @Column(name = "tong_tien", nullable = false)
    private BigDecimal tongTien;

    @Column(name = "ghi_chu")
    private String ghiChu;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    public PhieuNhap() {
    }

    public Long getMaPhieuNhap() {
        return maPhieuNhap;
    }

    public Long getMaKho() {
        return maKho;
    }

    public void setMaKho(Long maKho) {
        this.maKho = maKho;
    }

    public Long getMaNhaCungCap() {
        return maNhaCungCap;
    }

    public void setMaNhaCungCap(Long maNhaCungCap) {
        this.maNhaCungCap = maNhaCungCap;
    }

    public Long getMaNhanVien() {
        return maNhanVien;
    }

    public void setMaNhanVien(Long maNhanVien) {
        this.maNhanVien = maNhanVien;
    }

    public String getLoaiNhap() {
        return loaiNhap;
    }

    public void setLoaiNhap(String loaiNhap) {
        this.loaiNhap = loaiNhap;
    }

    public String getSoChungTu() {
        return soChungTu;
    }

    public void setSoChungTu(String soChungTu) {
        this.soChungTu = soChungTu;
    }

    public LocalDateTime getNgayNhap() {
        return ngayNhap;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}
