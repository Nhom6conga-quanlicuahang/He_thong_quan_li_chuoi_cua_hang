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

    @Column(name = "tien_khach_dua", precision = 18, scale = 2)
    private BigDecimal tienKhachDua;

    @Column(name = "tien_thua", precision = 18, scale = 2)
    private BigDecimal tienThua;

    @Column(name = "ma_giao_dich_ngan_hang", length = 100)
    private String maGiaoDichNganHang;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThai trangThai = TrangThai.DA_THANH_TOAN;

    @Column(name = "thoi_gian_thanh_toan", nullable = false)
    private LocalDateTime thoiGianThanhToan = LocalDateTime.now();

    public enum PhuongThuc { TIEN_MAT, QR_NGAN_HANG, THE, DIEM_THUONG }
    public enum TrangThai { CHO_THANH_TOAN, DA_THANH_TOAN, THAT_BAI, DA_HOAN }

    public Long getMaThanhToan() { return maThanhToan; }
    public void setMaThanhToan(Long maThanhToan) { this.maThanhToan = maThanhToan; }
    public Long getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(Long maHoaDon) { this.maHoaDon = maHoaDon; }
    public PhuongThuc getPhuongThuc() { return phuongThuc; }
    public void setPhuongThuc(PhuongThuc phuongThuc) { this.phuongThuc = phuongThuc; }
    public BigDecimal getSoTien() { return soTien; }
    public void setSoTien(BigDecimal soTien) { this.soTien = soTien; }
    public BigDecimal getTienKhachDua() { return tienKhachDua; }
    public void setTienKhachDua(BigDecimal tienKhachDua) { this.tienKhachDua = tienKhachDua; }
    public BigDecimal getTienThua() { return tienThua; }
    public void setTienThua(BigDecimal tienThua) { this.tienThua = tienThua; }
    public String getMaGiaoDichNganHang() { return maGiaoDichNganHang; }
    public void setMaGiaoDichNganHang(String maGiaoDichNganHang) { this.maGiaoDichNganHang = maGiaoDichNganHang; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public LocalDateTime getThoiGianThanhToan() { return thoiGianThanhToan; }
    public void setThoiGianThanhToan(LocalDateTime thoiGianThanhToan) { this.thoiGianThanhToan = thoiGianThanhToan; }
}
