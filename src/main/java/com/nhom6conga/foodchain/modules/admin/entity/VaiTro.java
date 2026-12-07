package com.nhom6conga.foodchain.modules.admin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vai_tro")
public class VaiTro {

    @Id
    @Column(name = "ma_vai_tro")
    private Long maVaiTro;

    @Column(name = "ma_vai_tro_code", nullable = false)
    private String maVaiTroCode;

    @Column(name = "ten_vai_tro", nullable = false)
    private String tenVaiTro;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    protected VaiTro() {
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

    public String getTrangThai() {
        return trangThai;
    }
}