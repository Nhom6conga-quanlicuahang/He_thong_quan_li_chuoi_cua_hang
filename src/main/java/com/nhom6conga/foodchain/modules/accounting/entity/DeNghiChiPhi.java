package com.nhom6conga.foodchain.modules.accounting.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "de_nghi_chi_phi")
public class DeNghiChiPhi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_de_nghi_chi")
    private Long maDeNghiChi;

    @Column(name = "ma_cua_hang", nullable = false)
    private Long maCuaHang;

    @Column(name = "ma_nguoi_de_nghi", nullable = false)
    private Long maNguoiDeNghi;

    @Column(name = "ma_ke_toan_kiem_tra")
    private Long maKeToanKiemTra;

    @Column(name = "ma_nguoi_duyet")
    private Long maNguoiDuyet;

    @Column(name = "so_de_nghi", nullable = false, unique = true, length = 50)
    private String soDeNghi;

    @Column(name = "noi_dung", nullable = false, length = 500)
    private String noiDung;

    @Column(name = "so_tien_de_xuat", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTienDeXuat;

    @Column(name = "chung_tu_minh_chung", length = 500)
    private String chungTuMinhChung;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai = "CHO_KIEM_TRA";

    @Column(name = "tao_luc", nullable = false, insertable = false, updatable = false)
    private LocalDateTime taoLuc;

    public DeNghiChiPhi() {
    }

    public Long getMaDeNghiChi() {
        return maDeNghiChi;
    }

    public Long getMaCuaHang() {
        return maCuaHang;
    }

    public void setMaCuaHang(Long maCuaHang) {
        this.maCuaHang = maCuaHang;
    }

    public Long getMaNguoiDeNghi() {
        return maNguoiDeNghi;
    }

    public void setMaNguoiDeNghi(Long maNguoiDeNghi) {
        this.maNguoiDeNghi = maNguoiDeNghi;
    }

    public Long getMaKeToanKiemTra() {
        return maKeToanKiemTra;
    }

    public void setMaKeToanKiemTra(Long maKeToanKiemTra) {
        this.maKeToanKiemTra = maKeToanKiemTra;
    }

    public Long getMaNguoiDuyet() {
        return maNguoiDuyet;
    }

    public void setMaNguoiDuyet(Long maNguoiDuyet) {
        this.maNguoiDuyet = maNguoiDuyet;
    }

    public String getSoDeNghi() {
        return soDeNghi;
    }

    public void setSoDeNghi(String soDeNghi) {
        this.soDeNghi = soDeNghi;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public BigDecimal getSoTienDeXuat() {
        return soTienDeXuat;
    }

    public void setSoTienDeXuat(BigDecimal soTienDeXuat) {
        this.soTienDeXuat = soTienDeXuat;
    }

    public String getChungTuMinhChung() {
        return chungTuMinhChung;
    }

    public void setChungTuMinhChung(String chungTuMinhChung) {
        this.chungTuMinhChung = chungTuMinhChung;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getTaoLuc() {
        return taoLuc;
    }
}