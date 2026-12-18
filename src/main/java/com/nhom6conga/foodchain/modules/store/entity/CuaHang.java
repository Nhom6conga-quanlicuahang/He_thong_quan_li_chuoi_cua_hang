package com.nhom6conga.foodchain.modules.store.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "cua_hang")
public class CuaHang {

    public static final String TRANG_THAI_HOAT_DONG = "HOAT_DONG";
    public static final String TRANG_THAI_TAM_NGUNG = "TAM_NGUNG";
    public static final String TRANG_THAI_DONG_CUA = "DONG_CUA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_cua_hang")
    private Long maCuaHang;

    @Column(name = "ma_khu_vuc", nullable = false)
    private Long maKhuVuc;

    @Column(name = "ma_cua_hang_cha")
    private Long maCuaHangCha;

    @Column(name = "ma_cua_hang_code", nullable = false, length = 30, unique = true)
    private String maCuaHangCode;

    @Column(name = "ten_cua_hang", nullable = false, length = 150)
    private String tenCuaHang;

    @Column(name = "dia_chi", nullable = false, length = 255)
    private String diaChi;

    @Column(name = "so_dien_thoai", length = 20)
    private String soDienThoai;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "ngay_khai_truong")
    private LocalDate ngayKhaiTruong;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    @Column(name = "tao_luc", insertable = false, updatable = false)
    private LocalDateTime taoLuc;

    public CuaHang() {
    }

    public Long getMaCuaHang() {
        return maCuaHang;
    }

    public void setMaCuaHang(Long maCuaHang) {
        this.maCuaHang = maCuaHang;
    }

    public Long getMaKhuVuc() {
        return maKhuVuc;
    }

    public void setMaKhuVuc(Long maKhuVuc) {
        this.maKhuVuc = maKhuVuc;
    }

    public Long getMaCuaHangCha() {
        return maCuaHangCha;
    }

    public void setMaCuaHangCha(Long maCuaHangCha) {
        this.maCuaHangCha = maCuaHangCha;
    }

    public String getMaCuaHangCode() {
        return maCuaHangCode;
    }

    public void setMaCuaHangCode(String maCuaHangCode) {
        this.maCuaHangCode = maCuaHangCode;
    }

    public String getTenCuaHang() {
        return tenCuaHang;
    }

    public void setTenCuaHang(String tenCuaHang) {
        this.tenCuaHang = tenCuaHang;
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

    public LocalDate getNgayKhaiTruong() {
        return ngayKhaiTruong;
    }

    public void setNgayKhaiTruong(LocalDate ngayKhaiTruong) {
        this.ngayKhaiTruong = ngayKhaiTruong;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getTaoLuc() {
        return taoLuc;
    }
}