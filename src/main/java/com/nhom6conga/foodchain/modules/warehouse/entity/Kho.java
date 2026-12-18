package com.nhom6conga.foodchain.modules.warehouse.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "kho")
public class Kho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_kho")
    private Long maKho;

    @Column(name = "ma_cua_hang", nullable = false)
    private Long maCuaHang;

    @Column(name = "ma_kho_code", nullable = false, length = 30)
    private String maKhoCode;

    @Column(name = "ten_kho", nullable = false, length = 150)
    private String tenKho;

    @Column(name = "dia_chi", length = 255)
    private String diaChi;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    public Kho() {
    }

    public Long getMaKho() {
        return maKho;
    }

    public void setMaKho(Long maKho) {
        this.maKho = maKho;
    }

    public Long getMaCuaHang() {
        return maCuaHang;
    }

    public void setMaCuaHang(Long maCuaHang) {
        this.maCuaHang = maCuaHang;
    }

    public String getMaKhoCode() {
        return maKhoCode;
    }

    public void setMaKhoCode(String maKhoCode) {
        this.maKhoCode = maKhoCode;
    }

    public String getTenKho() {
        return tenKho;
    }

    public void setTenKho(String tenKho) {
        this.tenKho = tenKho;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}