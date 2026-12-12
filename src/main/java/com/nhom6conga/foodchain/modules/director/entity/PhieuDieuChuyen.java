package com.nhom6conga.foodchain.modules.director.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "phieu_dieu_chuyen")
public class PhieuDieuChuyen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_dieu_chuyen")
    private Long maDieuChuyen;

    // Các trường maKho* là FK tới kho; ma*Boi là FK tới tai_khoan.
    @Column(name = "ma_kho_xuat", nullable = false)
    private Long maKhoXuat;

    @Column(name = "ma_kho_nhan", nullable = false)
    private Long maKhoNhan;

    @Column(name = "ma_yeu_cau_boi", nullable = false)
    private Long maYeuCauBoi;

    @Column(name = "ma_duyet_boi")
    private Long maDuyetBoi;

    @Column(name = "ma_xuat_boi")
    private Long maXuatBoi;

    @Column(name = "ma_nhan_boi")
    private Long maNhanBoi;

    @Column(name = "so_phieu", nullable = false, unique = true, length = 50)
    private String soPhieu;

    @Column(name = "tao_luc", nullable = false, insertable = false, updatable = false)
    private LocalDateTime taoLuc;

    @Column(name = "xuat_luc")
    private LocalDateTime xuatLuc;

    @Column(name = "nhan_luc")
    private LocalDateTime nhanLuc;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    @Column(name = "ghi_chu", length = 500)
    private String ghiChu;

    protected PhieuDieuChuyen() {}

    public Long getMaDieuChuyen() { return maDieuChuyen; }
    public Long getMaKhoXuat() { return maKhoXuat; }
    public void setMaKhoXuat(Long value) { this.maKhoXuat = value; }
    public Long getMaKhoNhan() { return maKhoNhan; }
    public void setMaKhoNhan(Long value) { this.maKhoNhan = value; }
    public Long getMaYeuCauBoi() { return maYeuCauBoi; }
    public void setMaYeuCauBoi(Long value) { this.maYeuCauBoi = value; }
    public Long getMaDuyetBoi() { return maDuyetBoi; }
    public void setMaDuyetBoi(Long value) { this.maDuyetBoi = value; }
    public Long getMaXuatBoi() { return maXuatBoi; }
    public void setMaXuatBoi(Long value) { this.maXuatBoi = value; }
    public Long getMaNhanBoi() { return maNhanBoi; }
    public void setMaNhanBoi(Long value) { this.maNhanBoi = value; }
    public String getSoPhieu() { return soPhieu; }
    public void setSoPhieu(String value) { this.soPhieu = value; }
    public LocalDateTime getTaoLuc() { return taoLuc; }
    public LocalDateTime getXuatLuc() { return xuatLuc; }
    public void setXuatLuc(LocalDateTime value) { this.xuatLuc = value; }
    public LocalDateTime getNhanLuc() { return nhanLuc; }
    public void setNhanLuc(LocalDateTime value) { this.nhanLuc = value; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String value) { this.trangThai = value; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String value) { this.ghiChu = value; }
}
