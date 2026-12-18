package com.nhom6conga.foodchain.modules.customer.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "danh_gia_san_pham")
public class DanhGiaSanPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_danh_gia")
    private Long maDanhGia;

    @Column(name = "ma_khach_hang", nullable = false)
    private Long maKhachHang;

    @Column(name = "ma_san_pham", nullable = false)
    private Long maSanPham;

    @Column(name = "ma_hoa_don", nullable = false)
    private Long maHoaDon;

    @Column(name = "so_sao", nullable = false)
    private Byte soSao;

    @Column(name = "phan_loai", length = 50)
    private String phanLoai;

    @Column(name = "nhan_xet", length = 1000)
    private String nhanXet;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThai trangThai = TrangThai.CHO_DUYET;

    @Column(name = "ngay_danh_gia", nullable = false)
    private LocalDateTime ngayDanhGia = LocalDateTime.now();

    public enum TrangThai { CHO_DUYET, DA_DUYET, TU_CHOI }

    public Long getMaDanhGia() { return maDanhGia; }
    public void setMaDanhGia(Long maDanhGia) { this.maDanhGia = maDanhGia; }
    public Long getMaKhachHang() { return maKhachHang; }
    public void setMaKhachHang(Long maKhachHang) { this.maKhachHang = maKhachHang; }
    public Long getMaSanPham() { return maSanPham; }
    public void setMaSanPham(Long maSanPham) { this.maSanPham = maSanPham; }
    public Long getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(Long maHoaDon) { this.maHoaDon = maHoaDon; }
    public Byte getSoSao() { return soSao; }
    public void setSoSao(Byte soSao) { this.soSao = soSao; }
    public String getPhanLoai() { return phanLoai; }
    public void setPhanLoai(String phanLoai) { this.phanLoai = phanLoai; }
    public String getNhanXet() { return nhanXet; }
    public void setNhanXet(String nhanXet) { this.nhanXet = nhanXet; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public LocalDateTime getNgayDanhGia() { return ngayDanhGia; }
    public void setNgayDanhGia(LocalDateTime ngayDanhGia) { this.ngayDanhGia = ngayDanhGia; }
}
