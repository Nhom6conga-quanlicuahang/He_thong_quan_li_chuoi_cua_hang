package com.nhom6conga.foodchain.modules.warehouse.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "phieu_xuat")
public class PhieuXuat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_phieu_xuat")
    private Long maPhieuXuat;

    @Column(name = "ma_kho", nullable = false)
    private Long maKho;

    @Column(name = "ma_nhan_vien", nullable = false)
    private Long maNhanVien;

    @Column(name = "loai_xuat", nullable = false)
    private String loaiXuat;

    @Column(name = "so_chung_tu", nullable = false, unique = true)
    private String soChungTu;

    @Column(name = "ngay_xuat", insertable = false, updatable = false)
    private LocalDateTime ngayXuat;

    @Column(name = "ly_do")
    private String lyDo;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    public PhieuXuat() {
    }

    public Long getMaPhieuXuat() {
        return maPhieuXuat;
    }

    public Long getMaKho() {
        return maKho;
    }

    public void setMaKho(Long maKho) {
        this.maKho = maKho;
    }

    public Long getMaNhanVien() {
        return maNhanVien;
    }

    public void setMaNhanVien(Long maNhanVien) {
        this.maNhanVien = maNhanVien;
    }

    public String getLoaiXuat() {
        return loaiXuat;
    }

    public void setLoaiXuat(String loaiXuat) {
        this.loaiXuat = loaiXuat;
    }

    public String getSoChungTu() {
        return soChungTu;
    }

    public void setSoChungTu(String soChungTu) {
        this.soChungTu = soChungTu;
    }

    public LocalDateTime getNgayXuat() {
        return ngayXuat;
    }

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}
