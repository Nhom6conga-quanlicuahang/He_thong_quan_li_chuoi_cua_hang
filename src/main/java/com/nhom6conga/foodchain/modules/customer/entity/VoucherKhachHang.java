package com.nhom6conga.foodchain.modules.customer.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "voucher_khach_hang")
public class VoucherKhachHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_voucher_kh")
    private Long maVoucherKh;

    @Column(name = "ma_voucher", nullable = false)
    private Long maVoucher;

    @Column(name = "ma_khach_hang", nullable = false)
    private Long maKhachHang;

    @Column(name = "ngay_nhan", nullable = false)
    private LocalDateTime ngayNhan = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThai trangThai = TrangThai.CHUA_DUNG;

    public enum TrangThai { CHUA_DUNG, DA_DUNG, HET_HAN }

    public Long getMaVoucherKh() { return maVoucherKh; }
    public void setMaVoucherKh(Long maVoucherKh) { this.maVoucherKh = maVoucherKh; }
    public Long getMaVoucher() { return maVoucher; }
    public void setMaVoucher(Long maVoucher) { this.maVoucher = maVoucher; }
    public Long getMaKhachHang() { return maKhachHang; }
    public void setMaKhachHang(Long maKhachHang) { this.maKhachHang = maKhachHang; }
    public LocalDateTime getNgayNhan() { return ngayNhan; }
    public void setNgayNhan(LocalDateTime ngayNhan) { this.ngayNhan = ngayNhan; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
}
