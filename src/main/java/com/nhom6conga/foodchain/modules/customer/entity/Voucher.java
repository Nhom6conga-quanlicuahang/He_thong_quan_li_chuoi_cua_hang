package com.nhom6conga.foodchain.modules.customer.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "voucher")
public class Voucher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_voucher")
    private Long maVoucher;

    @Column(name = "ma_voucher_code", unique = true, nullable = false, length = 40)
    private String maVoucherCode;

    @Column(name = "ten_voucher", nullable = false, length = 100)
    private String tenVoucher;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_giam", nullable = false)
    private LoaiGiam loaiGiam;

    @Column(name = "gia_tri_giam", nullable = false, precision = 18, scale = 2)
    private BigDecimal giaTriGiam;

    @Column(name = "gia_tri_don_toi_thieu", nullable = false, precision = 18, scale = 2)
    private BigDecimal giaTriDonToiThieu = BigDecimal.ZERO;

    @Column(name = "giam_toi_da", precision = 18, scale = 2)
    private BigDecimal giamToiDa;

    @Column(name = "ngay_bat_dau", nullable = false)
    private LocalDate ngayBatDau;

    @Column(name = "ngay_het_han", nullable = false)
    private LocalDate ngayHetHan;

    @Column(name = "mo_ta", length = 500)
    private String moTa;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThai trangThai = TrangThai.HOAT_DONG;

    public enum LoaiGiam { PHAN_TRAM, SO_TIEN }
    public enum TrangThai { HOAT_DONG, NGUNG }

    public Long getMaVoucher() { return maVoucher; }
    public void setMaVoucher(Long maVoucher) { this.maVoucher = maVoucher; }
    public String getMaVoucherCode() { return maVoucherCode; }
    public void setMaVoucherCode(String maVoucherCode) { this.maVoucherCode = maVoucherCode; }
    public String getTenVoucher() { return tenVoucher; }
    public void setTenVoucher(String tenVoucher) { this.tenVoucher = tenVoucher; }
    public LoaiGiam getLoaiGiam() { return loaiGiam; }
    public void setLoaiGiam(LoaiGiam loaiGiam) { this.loaiGiam = loaiGiam; }
    public BigDecimal getGiaTriGiam() { return giaTriGiam; }
    public void setGiaTriGiam(BigDecimal giaTriGiam) { this.giaTriGiam = giaTriGiam; }
    public BigDecimal getGiaTriDonToiThieu() { return giaTriDonToiThieu; }
    public void setGiaTriDonToiThieu(BigDecimal giaTriDonToiThieu) { this.giaTriDonToiThieu = giaTriDonToiThieu; }
    public BigDecimal getGiamToiDa() { return giamToiDa; }
    public void setGiamToiDa(BigDecimal giamToiDa) { this.giamToiDa = giamToiDa; }
    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public LocalDate getNgayHetHan() { return ngayHetHan; }
    public void setNgayHetHan(LocalDate ngayHetHan) { this.ngayHetHan = ngayHetHan; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
}
