
package com.nhom6conga.foodchain.modules.director.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hoa_don")
public class HoaDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_hoa_don")
    private Long maHoaDon;

    @Column(name = "ma_hoa_don_code",
            nullable = false, length = 50)
    private String maHoaDonCode;

    @Column(name = "ma_cua_hang", nullable = false)
    private Long maCuaHang;

    @Column(name = "ma_ca_lam", nullable = false)
    private Long maCaLam;

    @Column(name = "ma_nhan_vien", nullable = false)
    private Long maNhanVien;

    @Column(name = "ma_khach_hang")
    private Long maKhachHang;

    @Column(name = "ngay_lap", nullable = false)
    private LocalDateTime ngayLap;

    @Column(name = "tong_tien_hang", nullable = false)
    private BigDecimal tongTienHang;

    @Column(name = "tien_giam", nullable = false)
    private BigDecimal tienGiam;

    @Column(name = "diem_su_dung", nullable = false)
    private BigDecimal diemSuDung;

    @Column(name = "tong_thanh_toan", nullable = false)
    private BigDecimal tongThanhToan;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    @Column(name = "ghi_chu", length = 500)
    private String ghiChu;

    protected HoaDon() {
    }

    public Long getMaHoaDon() {
        return maHoaDon;
    }

    public String getMaHoaDonCode() {
        return maHoaDonCode;
    }

    public Long getMaCuaHang() {
        return maCuaHang;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public BigDecimal getTongTienHang() {
        return tongTienHang;
    }

    public BigDecimal getTienGiam() {
        return tienGiam;
    }

    public BigDecimal getDiemSuDung() {
        return diemSuDung;
    }

    public BigDecimal getTongThanhToan() {
        return tongThanhToan;
    }

    public String getTrangThai() {
        return trangThai;
    }
}
