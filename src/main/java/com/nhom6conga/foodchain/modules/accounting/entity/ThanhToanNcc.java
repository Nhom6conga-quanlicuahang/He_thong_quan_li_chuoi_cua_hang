package com.nhom6conga.foodchain.modules.accounting.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "thanh_toan_ncc")
public class ThanhToanNcc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_thanh_toan_ncc")
    private Long maThanhToanNcc;

    @Column(name = "ma_cong_no", nullable = false)
    private Long maCongNo;

    @Column(name = "ma_nguoi_thuc_hien", nullable = false)
    private Long maNguoiThucHien;

    @Column(name = "so_phieu_chi", nullable = false, unique = true, length = 50)
    private String soPhieuChi;

    @Column(name = "so_tien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Column(name = "ngay_thanh_toan", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime ngayThanhToan;

    @Column(name = "ma_giao_dich_ngan_hang", length = 100)
    private String maGiaoDichNganHang;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai = "CHO_XAC_NHAN";

    @Column(name = "ghi_chu", length = 500)
    private String ghiChu;

    public ThanhToanNcc() {
    }

    public Long getMaThanhToanNcc() {
        return maThanhToanNcc;
    }

    public Long getMaCongNo() {
        return maCongNo;
    }

    public void setMaCongNo(Long maCongNo) {
        this.maCongNo = maCongNo;
    }

    public Long getMaNguoiThucHien() {
        return maNguoiThucHien;
    }

    public void setMaNguoiThucHien(Long maNguoiThucHien) {
        this.maNguoiThucHien = maNguoiThucHien;
    }

    public String getSoPhieuChi() {
        return soPhieuChi;
    }

    public void setSoPhieuChi(String soPhieuChi) {
        this.soPhieuChi = soPhieuChi;
    }

    public BigDecimal getSoTien() {
        return soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public LocalDateTime getNgayThanhToan() {
        return ngayThanhToan;
    }

    public String getMaGiaoDichNganHang() {
        return maGiaoDichNganHang;
    }

    public void setMaGiaoDichNganHang(String maGiaoDichNganHang) {
        this.maGiaoDichNganHang = maGiaoDichNganHang;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}