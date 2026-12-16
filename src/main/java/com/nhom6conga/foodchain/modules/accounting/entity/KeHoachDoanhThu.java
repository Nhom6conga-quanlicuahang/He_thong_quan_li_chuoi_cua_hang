package com.nhom6conga.foodchain.modules.accounting.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ke_hoach_doanh_thu")
public class KeHoachDoanhThu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_ke_hoach")
    private Long maKeHoach;

    @Column(name = "ma_khu_vuc")
    private Long maKhuVuc;

    @Column(name = "ma_cua_hang")
    private Long maCuaHang;

    @Column(name = "cap_ke_hoach", nullable = false)
    private String capKeHoach;

    @Column(name = "chu_ky", nullable = false)
    private String chuKy;

    @Column(name = "nam", nullable = false)
    private Integer nam;

    @Column(name = "quy")
    private Integer quy;

    @Column(name = "so_tien_muc_tieu", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTienMucTieu;

    @Column(name = "ma_nguoi_lap", nullable = false)
    private Long maNguoiLap;

    @Column(name = "ma_nguoi_duyet")
    private Long maNguoiDuyet;

    @Column(name = "ma_ke_hoach_cha")
    private Long maKeHoachCha;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai = "CHO_DUYET";

    @Column(name = "tao_luc", nullable = false, insertable = false, updatable = false)
    private LocalDateTime taoLuc;

    public KeHoachDoanhThu() {
    }

    public Long getMaKeHoach() {
        return maKeHoach;
    }

    public Long getMaKhuVuc() {
        return maKhuVuc;
    }

    public void setMaKhuVuc(Long maKhuVuc) {
        this.maKhuVuc = maKhuVuc;
    }

    public Long getMaCuaHang() {
        return maCuaHang;
    }

    public void setMaCuaHang(Long maCuaHang) {
        this.maCuaHang = maCuaHang;
    }

    public String getCapKeHoach() {
        return capKeHoach;
    }

    public void setCapKeHoach(String capKeHoach) {
        this.capKeHoach = capKeHoach;
    }

    public String getChuKy() {
        return chuKy;
    }

    public void setChuKy(String chuKy) {
        this.chuKy = chuKy;
    }

    public Integer getNam() {
        return nam;
    }

    public void setNam(Integer nam) {
        this.nam = nam;
    }

    public Integer getQuy() {
        return quy;
    }

    public void setQuy(Integer quy) {
        this.quy = quy;
    }

    public BigDecimal getSoTienMucTieu() {
        return soTienMucTieu;
    }

    public void setSoTienMucTieu(BigDecimal soTienMucTieu) {
        this.soTienMucTieu = soTienMucTieu;
    }

    public Long getMaNguoiLap() {
        return maNguoiLap;
    }

    public void setMaNguoiLap(Long maNguoiLap) {
        this.maNguoiLap = maNguoiLap;
    }

    public Long getMaNguoiDuyet() {
        return maNguoiDuyet;
    }

    public void setMaNguoiDuyet(Long maNguoiDuyet) {
        this.maNguoiDuyet = maNguoiDuyet;
    }

    public Long getMaKeHoachCha() {
        return maKeHoachCha;
    }

    public void setMaKeHoachCha(Long maKeHoachCha) {
        this.maKeHoachCha = maKeHoachCha;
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