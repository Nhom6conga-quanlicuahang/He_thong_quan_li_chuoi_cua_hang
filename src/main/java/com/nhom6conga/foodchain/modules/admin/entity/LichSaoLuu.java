package com.nhom6conga.foodchain.modules.admin.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lich_sao_luu")
public class LichSaoLuu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_sao_luu")
    private Long maSaoLuu;

    @Column(name = "ten_tep_sao_luu", nullable = false, length = 180)
    private String tenTepSaoLuu;

    @Column(name = "duong_dan", nullable = false, length = 500)
    private String duongDan;

    @Column(name = "loai_sao_luu", nullable = false, length = 20)
    private String loaiSaoLuu;

    @Column(name = "trang_thai", nullable = false, length = 20)
    private String trangThai;

    @Column(name = "thuc_hien_boi")
    private Long thucHienBoi;

    @Column(name = "thoi_gian", nullable = false)
    private LocalDateTime thoiGian;

    @Column(name = "ghi_chu", length = 500)
    private String ghiChu;

    public LichSaoLuu() {
    }
    public LichSaoLuu(
        String tenTepSaoLuu,
        String duongDan,
        String loaiSaoLuu,
        String trangThai,
        Long thucHienBoi,
        LocalDateTime thoiGian,
        String ghiChu) {
    this.tenTepSaoLuu = tenTepSaoLuu;
    this.duongDan = duongDan;
    this.loaiSaoLuu = loaiSaoLuu;
    this.trangThai = trangThai;
    this.thucHienBoi = thucHienBoi;
    this.thoiGian = thoiGian;
    this.ghiChu = ghiChu;
}
    public Long getMaSaoLuu() {
        return maSaoLuu;
    }

    public String getTenTepSaoLuu() {
        return tenTepSaoLuu;
    }

    public String getDuongDan() {
        return duongDan;
    }

    public String getLoaiSaoLuu() {
        return loaiSaoLuu;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public Long getThucHienBoi() {
        return thucHienBoi;
    }

    public LocalDateTime getThoiGian() {
        return thoiGian;
    }

    public String getGhiChu() {
        return ghiChu;
    }
}