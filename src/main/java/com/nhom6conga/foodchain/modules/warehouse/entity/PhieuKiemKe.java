package com.nhom6conga.foodchain.modules.warehouse.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "phieu_kiem_ke")
public class PhieuKiemKe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_kiem_ke")
    private Long maKiemKe;

    @Column(name = "ma_kho", nullable = false)
    private Long maKho;

    @Column(name = "ma_tao_boi", nullable = false)
    private Long maTaoBoi;

    @Column(name = "ma_duyet_boi")
    private Long maDuyetBoi;

    @Column(name = "so_phieu", nullable = false, unique = true, length = 50)
    private String soPhieu;

    @Column(name = "ngay_kiem_ke", insertable = false, updatable = false)
    private LocalDateTime ngayKiemKe;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai = "NHAP";

    @Column(name = "ghi_chu", length = 500)
    private String ghiChu;

    public Long getMaKiemKe() {
        return maKiemKe;
    }

    public void setMaKiemKe(Long maKiemKe) {
        this.maKiemKe = maKiemKe;
    }

    public Long getMaKho() {
        return maKho;
    }

    public void setMaKho(Long maKho) {
        this.maKho = maKho;
    }

    public Long getMaTaoBoi() {
        return maTaoBoi;
    }

    public void setMaTaoBoi(Long maTaoBoi) {
        this.maTaoBoi = maTaoBoi;
    }

    public Long getMaDuyetBoi() {
        return maDuyetBoi;
    }

    public void setMaDuyetBoi(Long maDuyetBoi) {
        this.maDuyetBoi = maDuyetBoi;
    }

    public String getSoPhieu() {
        return soPhieu;
    }

    public void setSoPhieu(String soPhieu) {
        this.soPhieu = soPhieu;
    }

    public LocalDateTime getNgayKiemKe() {
        return ngayKiemKe;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
