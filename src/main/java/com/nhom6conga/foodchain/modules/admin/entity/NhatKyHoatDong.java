package com.nhom6conga.foodchain.modules.admin.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "nhat_ky_hoat_dong")
public class NhatKyHoatDong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_nhat_ky")
    private Long maNhatKy;

    @Column(name = "ma_tai_khoan")
    private Long maTaiKhoan;

    @Column(name = "hanh_dong", nullable = false)
    private String hanhDong;

    @Column(name = "doi_tuong", nullable = false)
    private String doiTuong;

    @Column(name = "ma_doi_tuong")
    private Long maDoiTuong;

    @Column(name = "du_lieu_truoc", columnDefinition = "json")
    private String duLieuTruoc;

    @Column(name = "du_lieu_sau", columnDefinition = "json")
    private String duLieuSau;

    @Column(name = "dia_chi_ip")
    private String diaChiIp;

    @Column(name = "tao_luc", nullable = false)
    private LocalDateTime taoLuc;

    protected NhatKyHoatDong() {
    }

    public Long getMaNhatKy() {
        return maNhatKy;
    }

    public Long getMaTaiKhoan() {
        return maTaiKhoan;
    }

    public String getHanhDong() {
        return hanhDong;
    }

    public String getDoiTuong() {
        return doiTuong;
    }

    public Long getMaDoiTuong() {
        return maDoiTuong;
    }

    public String getDuLieuTruoc() {
        return duLieuTruoc;
    }

    public String getDuLieuSau() {
        return duLieuSau;
    }

    public String getDiaChiIp() {
        return diaChiIp;
    }

    public LocalDateTime getTaoLuc() {
        return taoLuc;
    }
    public NhatKyHoatDong(
        Long maTaiKhoan,
        String hanhDong,
        String doiTuong,
        Long maDoiTuong,
        String duLieuTruoc,
        String duLieuSau,
        String diaChiIp) {
    this.maTaiKhoan = maTaiKhoan;
    this.hanhDong = hanhDong;
    this.doiTuong = doiTuong;
    this.maDoiTuong = maDoiTuong;
    this.duLieuTruoc = duLieuTruoc;
    this.duLieuSau = duLieuSau;
    this.diaChiIp = diaChiIp;
    this.taoLuc = LocalDateTime.now();
    }
}
