package com.nhom6conga.foodchain.modules.admin.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "chuoi_cua_hang")
public class ChuoiCuaHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_chuoi")
    private Long maChuoi;

    @Column(name = "ten_chuoi", nullable = false, length = 150)
    private String tenChuoi;

    @Column(name = "ma_so_thue", unique = true, length = 30)
    private String maSoThue;

    @Column(name = "dia_chi", length = 255)
    private String diaChi;

    @Column(name = "so_dien_thoai", length = 20)
    private String soDienThoai;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "trang_thai", nullable = false, length = 20)
    private String trangThai;

    public ChuoiCuaHang() {
    }

    public Long getMaChuoi() {
        return maChuoi;
    }

    public String getTenChuoi() {
        return tenChuoi;
    }

    public void setTenChuoi(String tenChuoi) {
        this.tenChuoi = tenChuoi;
    }

    public String getMaSoThue() {
        return maSoThue;
    }

    public void setMaSoThue(String maSoThue) {
        this.maSoThue = maSoThue;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}