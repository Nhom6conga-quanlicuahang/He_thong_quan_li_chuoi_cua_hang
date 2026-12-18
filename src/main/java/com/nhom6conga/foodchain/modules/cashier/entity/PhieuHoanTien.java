package com.nhom6conga.foodchain.modules.cashier.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "phieu_hoan_tien")
public class PhieuHoanTien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_hoan_tien")
    private Long maHoanTien;

    @Column(name = "ma_tra_hang", unique = true, nullable = false)
    private Long maTraHang;

    @Column(name = "ma_thanh_toan_goc", nullable = false)
    private Long maThanhToanGoc;

    @Column(name = "ma_nguoi_thuc_hien", nullable = false)
    private Long maNguoiThucHien;

    @Column(name = "so_tien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Enumerated(EnumType.STRING)
    @Column(name = "phuong_thuc", nullable = false)
    private PhuongThuc phuongThuc;

    @Column(name = "ma_giao_dich_ngan_hang", length = 100)
    private String maGiaoDichNganHang;

    @Column(name = "ngay_hoan")
    private LocalDateTime ngayHoan;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThai trangThai = TrangThai.CHO_THUC_HIEN;

    @Column(name = "khach_xac_nhan", nullable = false)
    private Boolean khachXacNhan = false;

    public enum PhuongThuc { TIEN_MAT, QR_NGAN_HANG }
    public enum TrangThai { CHO_THUC_HIEN, DA_HOAN, THAT_BAI }

    public Long getMaHoanTien() { return maHoanTien; }
    public void setMaHoanTien(Long maHoanTien) { this.maHoanTien = maHoanTien; }
    public Long getMaTraHang() { return maTraHang; }
    public void setMaTraHang(Long maTraHang) { this.maTraHang = maTraHang; }
    public Long getMaThanhToanGoc() { return maThanhToanGoc; }
    public void setMaThanhToanGoc(Long maThanhToanGoc) { this.maThanhToanGoc = maThanhToanGoc; }
    public Long getMaNguoiThucHien() { return maNguoiThucHien; }
    public void setMaNguoiThucHien(Long maNguoiThucHien) { this.maNguoiThucHien = maNguoiThucHien; }
    public BigDecimal getSoTien() { return soTien; }
    public void setSoTien(BigDecimal soTien) { this.soTien = soTien; }
    public PhuongThuc getPhuongThuc() { return phuongThuc; }
    public void setPhuongThuc(PhuongThuc phuongThuc) { this.phuongThuc = phuongThuc; }
    public String getMaGiaoDichNganHang() { return maGiaoDichNganHang; }
    public void setMaGiaoDichNganHang(String maGiaoDichNganHang) { this.maGiaoDichNganHang = maGiaoDichNganHang; }
    public LocalDateTime getNgayHoan() { return ngayHoan; }
    public void setNgayHoan(LocalDateTime ngayHoan) { this.ngayHoan = ngayHoan; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public Boolean getKhachXacNhan() { return khachXacNhan; }
    public void setKhachXacNhan(Boolean khachXacNhan) { this.khachXacNhan = khachXacNhan; }
}
