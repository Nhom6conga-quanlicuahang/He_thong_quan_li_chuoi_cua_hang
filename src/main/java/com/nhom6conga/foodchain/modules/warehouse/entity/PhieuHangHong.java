package com.nhom6conga.foodchain.modules.warehouse.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "phieu_hang_hong")
public class PhieuHangHong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_hang_hong")
    private Long maHangHong;

    @Column(name = "ma_kho", nullable = false)
    private Long maKho;

    @Column(name = "ma_tao_boi", nullable = false)
    private Long maTaoBoi;

    @Column(name = "ma_duyet_boi")
    private Long maDuyetBoi;

    @Column(name = "so_phieu", nullable = false, unique = true, length = 50)
    private String soPhieu;

    @Column(name = "ngay_lap", nullable = false)
    private LocalDateTime ngayLap;

    @Column(name = "ly_do", nullable = false, length = 500)
    private String lyDo;

    @Column(name = "trang_thai", nullable = false, length = 20)
    private String trangThai;

    public Long getMaHangHong() {
        return maHangHong;
    }

    public void setMaHangHong(Long maHangHong) {
        this.maHangHong = maHangHong;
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

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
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
