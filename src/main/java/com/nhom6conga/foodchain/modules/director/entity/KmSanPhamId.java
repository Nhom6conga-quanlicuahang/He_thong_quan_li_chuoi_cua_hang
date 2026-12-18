package com.nhom6conga.foodchain.modules.director.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class KmSanPhamId implements Serializable {

    @Column(name = "ma_khuyen_mai")
    private Long maKhuyenMai;

    @Column(name = "ma_san_pham")
    private Long maSanPham;

    public KmSanPhamId() {}

    public KmSanPhamId(Long maKhuyenMai, Long maSanPham) {
        this.maKhuyenMai = maKhuyenMai;
        this.maSanPham = maSanPham;
    }

    public Long getMaKhuyenMai() { return maKhuyenMai; }
    public void setMaKhuyenMai(Long value) { this.maKhuyenMai = value; }
    public Long getMaSanPham() { return maSanPham; }
    public void setMaSanPham(Long value) { this.maSanPham = value; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KmSanPhamId that)) return false;
        return Objects.equals(maKhuyenMai, that.maKhuyenMai)
                && Objects.equals(maSanPham, that.maSanPham);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maKhuyenMai, maSanPham);
    }
}
