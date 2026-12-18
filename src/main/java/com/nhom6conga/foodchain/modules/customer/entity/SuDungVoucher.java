package com.nhom6conga.foodchain.modules.customer.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "su_dung_voucher")
public class SuDungVoucher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_su_dung")
    private Long maSuDung;

    @Column(name = "ma_voucher_kh", nullable = false)
    private Long maVoucherKh;

    @Column(name = "ma_hoa_don", nullable = false)
    private Long maHoaDon;

    @Column(name = "thoi_diem_su_dung", nullable = false)
    private LocalDateTime thoiDiemSuDung = LocalDateTime.now();

    @Column(name = "so_tien_giam", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTienGiam = BigDecimal.ZERO;

    @Column(name = "so_tien_thanh_toan_cuoi", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTienThanhToanCuoi = BigDecimal.ZERO;

    public Long getMaSuDung() { return maSuDung; }
    public void setMaSuDung(Long maSuDung) { this.maSuDung = maSuDung; }
    public Long getMaVoucherKh() { return maVoucherKh; }
    public void setMaVoucherKh(Long maVoucherKh) { this.maVoucherKh = maVoucherKh; }
    public Long getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(Long maHoaDon) { this.maHoaDon = maHoaDon; }
    public LocalDateTime getThoiDiemSuDung() { return thoiDiemSuDung; }
    public void setThoiDiemSuDung(LocalDateTime thoiDiemSuDung) { this.thoiDiemSuDung = thoiDiemSuDung; }
    public BigDecimal getSoTienGiam() { return soTienGiam; }
    public void setSoTienGiam(BigDecimal soTienGiam) { this.soTienGiam = soTienGiam; }
    public BigDecimal getSoTienThanhToanCuoi() { return soTienThanhToanCuoi; }
    public void setSoTienThanhToanCuoi(BigDecimal soTienThanhToanCuoi) { this.soTienThanhToanCuoi = soTienThanhToanCuoi; }
}
