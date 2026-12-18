package com.nhom6conga.foodchain.modules.warehouse.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ct_kiem_ke")
public class CtKiemKe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_ct_kiem_ke")
    private Long maCtKiemKe;

    @Column(name = "ma_kiem_ke", nullable = false)
    private Long maKiemKe;

    @Column(name = "ma_san_pham", nullable = false)
    private Long maSanPham;

    @Column(name = "ma_lo_hang")
    private Long maLoHang;

    @Column(name = "so_luong_he_thong", nullable = false)
    private BigDecimal soLuongHeThong;

    @Column(name = "so_luong_thuc_te", nullable = false)
    private BigDecimal soLuongThucTe;

    @Column(name = "ly_do_chenh_lech", length = 500)
    private String lyDoChenhLech;

    public Long getMaCtKiemKe() {
        return maCtKiemKe;
    }

    public void setMaCtKiemKe(Long maCtKiemKe) {
        this.maCtKiemKe = maCtKiemKe;
    }

    public Long getMaKiemKe() {
        return maKiemKe;
    }

    public void setMaKiemKe(Long maKiemKe) {
        this.maKiemKe = maKiemKe;
    }

    public Long getMaSanPham() {
        return maSanPham;
    }

    public void setMaSanPham(Long maSanPham) {
        this.maSanPham = maSanPham;
    }

    public Long getMaLoHang() {
        return maLoHang;
    }

    public void setMaLoHang(Long maLoHang) {
        this.maLoHang = maLoHang;
    }

    public BigDecimal getSoLuongHeThong() {
        return soLuongHeThong;
    }

    public void setSoLuongHeThong(BigDecimal soLuongHeThong) {
        this.soLuongHeThong = soLuongHeThong;
    }

    public BigDecimal getSoLuongThucTe() {
        return soLuongThucTe;
    }

    public void setSoLuongThucTe(BigDecimal soLuongThucTe) {
        this.soLuongThucTe = soLuongThucTe;
    }

    public String getLyDoChenhLech() {
        return lyDoChenhLech;
    }

    public void setLyDoChenhLech(String lyDoChenhLech) {
        this.lyDoChenhLech = lyDoChenhLech;
    }
}
