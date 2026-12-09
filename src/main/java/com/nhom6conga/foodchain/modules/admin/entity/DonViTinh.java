package com.nhom6conga.foodchain.modules.admin.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "don_vi_tinh")
public class DonViTinh {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_don_vi")
    private Long maDonVi;

    @Column(name = "ma_don_vi_code", nullable = false, unique = true, length = 30)
    private String maDonViCode;

    @Column(name = "ten_don_vi", nullable = false, unique = true, length = 80)
    private String tenDonVi;

    @Column(name = "mo_ta", length = 255)
    private String moTa;

    @Column(name = "trang_thai", nullable = false, length = 20)
    private String trangThai;

    public DonViTinh() {
    }

    public Long getMaDonVi() {
        return maDonVi;
    }

    public String getMaDonViCode() {
        return maDonViCode;
    }

    public void setMaDonViCode(String maDonViCode) {
        this.maDonViCode = maDonViCode;
    }

    public String getTenDonVi() {
        return tenDonVi;
    }

    public void setTenDonVi(String tenDonVi) {
        this.tenDonVi = tenDonVi;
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
