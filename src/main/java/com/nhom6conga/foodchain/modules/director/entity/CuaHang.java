
package com.nhom6conga.foodchain.modules.director.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "cua_hang")
public class CuaHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_cua_hang")
    private Long maCuaHang;

    @Column(name = "ma_khu_vuc", nullable = false)
    private Long maKhuVuc;

    @Column(name = "ma_cua_hang_cha")
    private Long maCuaHangCha;

    @Column(name = "ma_cua_hang_code",
            nullable = false, length = 30)
    private String maCuaHangCode;

    @Column(name = "ten_cua_hang",
            nullable = false, length = 150)
    private String tenCuaHang;

    @Column(name = "dia_chi",
            nullable = false, length = 255)
    private String diaChi;

    @Column(name = "so_dien_thoai", length = 20)
    private String soDienThoai;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "ngay_khai_truong")
    private LocalDate ngayKhaiTruong;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    @Column(name = "tao_luc", insertable = false,
            updatable = false)
    private LocalDateTime taoLuc;

    protected CuaHang() {
    }

    public Long getMaCuaHang() {
        return maCuaHang;
    }

    public Long getMaKhuVuc() {
        return maKhuVuc;
    }

    public Long getMaCuaHangCha() {
        return maCuaHangCha;
    }

    public String getMaCuaHangCode() {
        return maCuaHangCode;
    }

    public String getTenCuaHang() {
        return tenCuaHang;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getNgayKhaiTruong() {
        return ngayKhaiTruong;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public LocalDateTime getTaoLuc() {
        return taoLuc;
    }
}
