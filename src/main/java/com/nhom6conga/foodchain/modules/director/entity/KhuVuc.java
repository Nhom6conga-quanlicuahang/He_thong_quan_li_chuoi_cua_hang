
package com.nhom6conga.foodchain.modules.director.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "khu_vuc")
public class KhuVuc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_khu_vuc")
    private Long maKhuVuc;

    @Column(name = "ma_chuoi", nullable = false)
    private Long maChuoi;

    @Column(name = "ten_khu_vuc", nullable = false, length = 120)
    private String tenKhuVuc;

    @Column(name = "mo_ta", length = 500)
    private String moTa;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    protected KhuVuc() {
    }

    public Long getMaKhuVuc() {
        return maKhuVuc;
    }

    public Long getMaChuoi() {
        return maChuoi;
    }

    public String getTenKhuVuc() {
        return tenKhuVuc;
    }

    public String getMoTa() {
        return moTa;
    }

    public String getTrangThai() {
        return trangThai;
    }
}
