package com.nhom6conga.foodchain.modules.admin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tai_khoan_vai_tro")
public class TaiKhoanVaiTro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_gan_vai_tro")
    private Long maGanVaiTro;

    @Column(name = "ma_tai_khoan", nullable = false)
    private Long maTaiKhoan;

    @Column(name = "ma_vai_tro", nullable = false)
    private Long maVaiTro;

    @Column(name = "pham_vi_loai", nullable = false)
    private String phamViLoai;

    @Column(name = "ma_pham_vi", nullable = false)
    private Long maPhamVi;

    protected TaiKhoanVaiTro() {
    }

    public TaiKhoanVaiTro(
            Long maTaiKhoan,
            Long maVaiTro,
            String phamViLoai,
            Long maPhamVi) {
        this.maTaiKhoan = maTaiKhoan;
        this.maVaiTro = maVaiTro;
        this.phamViLoai = phamViLoai;
        this.maPhamVi = maPhamVi;
    }

    public Long getMaGanVaiTro() {
        return maGanVaiTro;
    }

    public Long getMaTaiKhoan() {
        return maTaiKhoan;
    }

    public Long getMaVaiTro() {
        return maVaiTro;
    }

    public String getPhamViLoai() {
        return phamViLoai;
    }

    public Long getMaPhamVi() {
        return maPhamVi;
    }
}
