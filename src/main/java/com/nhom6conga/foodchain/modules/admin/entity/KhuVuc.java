package com.nhom6conga.foodchain.modules.admin.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "khu_vuc")
public class KhuVuc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_khu_vuc")
    private Long maKhuVuc;

    @Column(name = "ma_chuoi", nullable = false)
    private Long maChuoi;

    @Column(name = "ten_khu_vuc", nullable = false, length = 120)
    private String tenKhuVuc;

    @Column(name = "mo_ta", length = 500)
    private String moTa;

    @Column(name = "trang_thai", nullable = false, length = 20)
    private String trangThai;

    public KhuVuc() {
    }

    public Long getMaKhuVuc() {
        return maKhuVuc;
    }

    public Long getMaChuoi() {
        return maChuoi;
    }

    public void setMaChuoi(Long maChuoi) {
        this.maChuoi = maChuoi;
    }

    public String getTenKhuVuc() {
        return tenKhuVuc;
    }

    public void setTenKhuVuc(String tenKhuVuc) {
        this.tenKhuVuc = tenKhuVuc;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}