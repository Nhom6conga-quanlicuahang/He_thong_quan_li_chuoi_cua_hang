package com.nhom6conga.foodchain.modules.warehouse.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ton_kho")
public class TonKho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_ton_kho")
    private Long maTonKho;

    @Column(name = "ma_kho", nullable = false)
    private Long maKho;

    @Column(name = "ma_san_pham", nullable = false)
    private Long maSanPham;

    @Column(name = "ma_lo_hang")
    private Long maLoHang;

    // Cột được MySQL tự sinh, không được tự cập nhật
    @Column(name = "ma_lo_hang_khoa",
            insertable = false,
            updatable = false)
    private Long maLoHangKhoa;

    @Column(name = "so_luong", nullable = false)
    private BigDecimal soLuong;

    @Column(name = "cap_nhat_luc",
            insertable = false,
            updatable = false)
    private LocalDateTime capNhatLuc;

    public TonKho() {
    }

    public Long getMaTonKho() {
        return maTonKho;
    }

    public void setMaTonKho(Long maTonKho) {
        this.maTonKho = maTonKho;
    }

    public Long getMaKho() {
        return maKho;
    }

    public void setMaKho(Long maKho) {
        this.maKho = maKho;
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

    public Long getMaLoHangKhoa() {
        return maLoHangKhoa;
    }

    public BigDecimal getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(BigDecimal soLuong) {
        this.soLuong = soLuong;
    }

    public LocalDateTime getCapNhatLuc() {
        return capNhatLuc;
    }
}
