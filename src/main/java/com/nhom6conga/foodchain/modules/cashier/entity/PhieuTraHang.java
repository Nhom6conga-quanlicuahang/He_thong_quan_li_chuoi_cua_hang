package com.nhom6conga.foodchain.modules.cashier.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "phieu_tra_hang")
public class PhieuTraHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_tra_hang")
    private Long maTraHang;

    @Column(name = "ma_hoa_don", nullable = false)
    private Long maHoaDon;

    @Column(name = "ma_cua_hang", nullable = false)
    private Long maCuaHang;

    @Column(name = "ma_nguoi_tao", nullable = false)
    private Long maNguoiTao;

    @Column(name = "ma_nguoi_duyet")
    private Long maNguoiDuyet;

    @Column(name = "so_phieu", unique = true, nullable = false, length = 50)
    private String soPhieu;

    @Column(name = "ngay_tra", nullable = false)
    private LocalDateTime ngayTra = LocalDateTime.now();

    @Column(name = "ly_do", nullable = false, length = 500)
    private String lyDo;

    @Column(name = "tong_tien_hoan", nullable = false, precision = 18, scale = 2)
    private BigDecimal tongTienHoan = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThai trangThai = TrangThai.CHO_DUYET;

    public enum TrangThai { CHO_DUYET, DA_DUYET, TU_CHOI, DA_HOAN_TIEN }

    public Long getMaTraHang() { return maTraHang; }
    public void setMaTraHang(Long maTraHang) { this.maTraHang = maTraHang; }
    public Long getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(Long maHoaDon) { this.maHoaDon = maHoaDon; }
    public Long getMaCuaHang() { return maCuaHang; }
    public void setMaCuaHang(Long maCuaHang) { this.maCuaHang = maCuaHang; }
    public Long getMaNguoiTao() { return maNguoiTao; }
    public void setMaNguoiTao(Long maNguoiTao) { this.maNguoiTao = maNguoiTao; }
    public Long getMaNguoiDuyet() { return maNguoiDuyet; }
    public void setMaNguoiDuyet(Long maNguoiDuyet) { this.maNguoiDuyet = maNguoiDuyet; }
    public String getSoPhieu() { return soPhieu; }
    public void setSoPhieu(String soPhieu) { this.soPhieu = soPhieu; }
    public LocalDateTime getNgayTra() { return ngayTra; }
    public void setNgayTra(LocalDateTime ngayTra) { this.ngayTra = ngayTra; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
    public BigDecimal getTongTienHoan() { return tongTienHoan; }
    public void setTongTienHoan(BigDecimal tongTienHoan) { this.tongTienHoan = tongTienHoan; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
}
