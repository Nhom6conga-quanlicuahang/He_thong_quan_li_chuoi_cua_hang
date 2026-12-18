package com.nhom6conga.foodchain.modules.admin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vai_tro")
public class VaiTro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_vai_tro")
    private Long maVaiTro;

    @Column(name = "ma_vai_tro_code", nullable = false)
    private String maVaiTroCode;

    @Column(name = "ten_vai_tro", nullable = false)
    private String tenVaiTro;

    @Column(name = "mo_ta")
    private String moTa;

    @Column(name = "he_thong", nullable = false)
    private boolean heThong;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    protected VaiTro() {
    }

    public VaiTro(String maVaiTroCode, String tenVaiTro, String moTa) {
        this.maVaiTroCode = maVaiTroCode;
        this.tenVaiTro = tenVaiTro;
        this.moTa = moTa;
        this.heThong = false;
        this.trangThai = "HOAT_DONG";
    }

    public Long getMaVaiTro() {
        return maVaiTro;
    }

    public String getMaVaiTroCode() {
        return maVaiTroCode;
    }

    public String getTenVaiTro() {
        return tenVaiTro;
    }

    public String getMoTa() {
        return moTa;
    }

    public boolean isHeThong() {
        return heThong;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}