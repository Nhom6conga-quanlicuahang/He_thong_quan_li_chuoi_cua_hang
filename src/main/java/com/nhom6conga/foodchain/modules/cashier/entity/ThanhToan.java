package com.nhom6conga.foodchain.modules.cashier.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "thanh_toan")
public class ThanhToan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_thanh_toan")
    private Long maThanhToan;

    @Column(name = "ma_hoa_don", nullable = false)
    private Long maHoaDon;

    @Enumerated(EnumType.STRING)
    @Column(name = "phuong_thuc", nullable = false)
    private PhuongThuc phuongThuc;

    @Column(name = "so_tien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Column(name = "ma_giao_dich_ngan_hang", length = 100)
    private String maGiaoDichNganHang;

    @Column(name = "anh_minh_chung", length = 500)
    private String anhMinhChung;

    @Column(name = "xac_nhan_boi")
    private Long xacNhanBoi;

    @Column(name = "xac_nhan_luc")
    private LocalDateTime xacNhanLuc;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThai trangThai = TrangThai.CHO_THANH_TOAN;

    public enum PhuongThuc { TIEN_MAT, QR_NGAN_HANG }
    public enum TrangThai { CHO_THANH_TOAN, DA_THANH_TOAN, THAT_BAI }

    public Long getMaThanhToan() { return maThanhToan; }
    public void setMaThanhToan(Long maThanhToan) { this.maThanhToan = maThanhToan; }
    public Long getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(Long maHoaDon) { this.maHoaDon = maHoaDon; }
    public PhuongThuc getPhuongThuc() { return phuongThuc; }
    public void setPhuongThuc(PhuongThuc phuongThuc) { this.phuongThuc = phuongThuc; }
    public BigDecimal getSoTien() { return soTien; }
    public void setSoTien(BigDecimal soTien) { this.soTien = soTien; }
    public String getMaGiaoDichNganHang() { return maGiaoDichNganHang; }
    public void setMaGiaoDichNganHang(String maGiaoDichNganHang) { this.maGiaoDichNganHang = maGiaoDichNganHang; }
    public String getAnhMinhChung() { return anhMinhChung; }
    public void setAnhMinhChung(String anhMinhChung) { this.anhMinhChung = anhMinhChung; }
    public Long getXacNhanBoi() { return xacNhanBoi; }
    public void setXacNhanBoi(Long xacNhanBoi) { this.xacNhanBoi = xacNhanBoi; }
    public LocalDateTime getXacNhanLuc() { return xacNhanLuc; }
    public void setXacNhanLuc(LocalDateTime xacNhanLuc) { this.xacNhanLuc = xacNhanLuc; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
}
