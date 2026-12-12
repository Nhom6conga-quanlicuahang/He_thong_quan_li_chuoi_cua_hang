package com.nhom6conga.foodchain.modules.director.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "chuong_trinh_khuyen_mai")
public class ChuongTrinhKhuyenMai {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_khuyen_mai")
    private Long maKhuyenMai;

    @Column(name = "ma_khuyen_mai_code", nullable = false, unique = true, length = 40)
    private String maKhuyenMaiCode;

    @Column(name = "ten_khuyen_mai", nullable = false, length = 180)
    private String tenKhuyenMai;

    @Lob
    @Column(name = "mo_ta")
    private String moTa;

    @Column(name = "loai_giam", nullable = false)
    private String loaiGiam;

    @Column(name = "gia_tri_giam", nullable = false, precision = 18, scale = 2)
    private BigDecimal giaTriGiam;

    @Column(name = "giam_toi_da", precision = 18, scale = 2)
    private BigDecimal giamToiDa;

    @Column(name = "ngan_sach", precision = 18, scale = 2)
    private BigDecimal nganSach;

    @Column(name = "don_toi_thieu", nullable = false, precision = 18, scale = 2)
    private BigDecimal donToiThieu;

    @Column(name = "bat_dau", nullable = false)
    private LocalDateTime batDau;

    @Column(name = "ket_thuc", nullable = false)
    private LocalDateTime ketThuc;

    // FK tới tai_khoan; dùng ID để không tạo Entity TaiKhoan trùng.
    @Column(name = "nguoi_tao", nullable = false)
    private Long nguoiTao;

    @Column(name = "nguoi_duyet")
    private Long nguoiDuyet;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    protected ChuongTrinhKhuyenMai() {}

    public Long getMaKhuyenMai() { return maKhuyenMai; }
    public String getMaKhuyenMaiCode() { return maKhuyenMaiCode; }
    public void setMaKhuyenMaiCode(String value) { this.maKhuyenMaiCode = value; }
    public String getTenKhuyenMai() { return tenKhuyenMai; }
    public void setTenKhuyenMai(String value) { this.tenKhuyenMai = value; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String value) { this.moTa = value; }
    public String getLoaiGiam() { return loaiGiam; }
    public void setLoaiGiam(String value) { this.loaiGiam = value; }
    public BigDecimal getGiaTriGiam() { return giaTriGiam; }
    public void setGiaTriGiam(BigDecimal value) { this.giaTriGiam = value; }
    public BigDecimal getGiamToiDa() { return giamToiDa; }
    public void setGiamToiDa(BigDecimal value) { this.giamToiDa = value; }
    public BigDecimal getNganSach() { return nganSach; }
    public void setNganSach(BigDecimal value) { this.nganSach = value; }
    public BigDecimal getDonToiThieu() { return donToiThieu; }
    public void setDonToiThieu(BigDecimal value) { this.donToiThieu = value; }
    public LocalDateTime getBatDau() { return batDau; }
    public void setBatDau(LocalDateTime value) { this.batDau = value; }
    public LocalDateTime getKetThuc() { return ketThuc; }
    public void setKetThuc(LocalDateTime value) { this.ketThuc = value; }
    public Long getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(Long value) { this.nguoiTao = value; }
    public Long getNguoiDuyet() { return nguoiDuyet; }
    public void setNguoiDuyet(Long value) { this.nguoiDuyet = value; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String value) { this.trangThai = value; }
}
