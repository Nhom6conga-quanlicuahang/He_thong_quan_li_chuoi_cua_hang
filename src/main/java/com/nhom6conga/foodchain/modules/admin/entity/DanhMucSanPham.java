package com.nhom6conga.foodchain.modules.admin.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "danh_muc_san_pham")
public class DanhMucSanPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_danh_muc")
    private Long maDanhMuc;

    @Column(name = "ma_danh_muc_cha")
    private Long maDanhMucCha;

    @Column(name = "ma_danh_muc_code", nullable = false, unique = true, length = 30)
    private String maDanhMucCode;

    @Column(name = "ten_danh_muc", nullable = false, length = 120)
    private String tenDanhMuc;

    @Column(name = "mo_ta", length = 500)
    private String moTa;

    @Column(name = "trang_thai", nullable = false, length = 20)
    private String trangThai;

    public DanhMucSanPham() {
    }

    public Long getMaDanhMuc() {
        return maDanhMuc;
    }

    public Long getMaDanhMucCha() {
        return maDanhMucCha;
    }

    public void setMaDanhMucCha(Long maDanhMucCha) {
        this.maDanhMucCha = maDanhMucCha;
    }

    public String getMaDanhMucCode() {
        return maDanhMucCode;
    }

    public void setMaDanhMucCode(String maDanhMucCode) {
        this.maDanhMucCode = maDanhMucCode;
    }

    public String getTenDanhMuc() {
        return tenDanhMuc;
    }

    public void setTenDanhMuc(String tenDanhMuc) {
        this.tenDanhMuc = tenDanhMuc;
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
