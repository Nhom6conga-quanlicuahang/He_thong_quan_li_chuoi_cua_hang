package com.nhom6conga.foodchain.modules.customer.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "hinh_anh_danh_gia")
public class HinhAnhDanhGia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_hinh")
    private Long maHinh;

    @Column(name = "ma_danh_gia", nullable = false)
    private Long maDanhGia;

    @Column(name = "duong_dan", nullable = false, length = 255)
    private String duongDan;

    @Column(name = "dung_luong", nullable = false)
    private Integer dungLuong;

    @Column(name = "thu_tu", nullable = false)
    private Byte thuTu = 1;

    public Long getMaHinh() { return maHinh; }
    public void setMaHinh(Long maHinh) { this.maHinh = maHinh; }
    public Long getMaDanhGia() { return maDanhGia; }
    public void setMaDanhGia(Long maDanhGia) { this.maDanhGia = maDanhGia; }
    public String getDuongDan() { return duongDan; }
    public void setDuongDan(String duongDan) { this.duongDan = duongDan; }
    public Integer getDungLuong() { return dungLuong; }
    public void setDungLuong(Integer dungLuong) { this.dungLuong = dungLuong; }
    public Byte getThuTu() { return thuTu; }
    public void setThuTu(Byte thuTu) { this.thuTu = thuTu; }
}
