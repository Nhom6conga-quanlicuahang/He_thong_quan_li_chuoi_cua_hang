package com.nhom6conga.foodchain.modules.customer.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "so_du_diem")
public class SoDuDiem {

    @Id
    @Column(name = "ma_khach_hang")
    private Long maKhachHang;

    @Column(name = "diem_hien_co", nullable = false, precision = 18, scale = 2)
    private BigDecimal diemHienCo = BigDecimal.ZERO;

    @Column(name = "tong_chi_tieu", nullable = false, precision = 18, scale = 2)
    private BigDecimal tongChiTieu = BigDecimal.ZERO;

    @Column(name = "ma_hang")
    private Long maHang;

    @Column(name = "cap_nhat_luc", nullable = false)
    private LocalDateTime capNhatLuc = LocalDateTime.now();

    public Long getMaKhachHang() { return maKhachHang; }
    public void setMaKhachHang(Long maKhachHang) { this.maKhachHang = maKhachHang; }
    public BigDecimal getDiemHienCo() { return diemHienCo; }
    public void setDiemHienCo(BigDecimal diemHienCo) { this.diemHienCo = diemHienCo; }
    public BigDecimal getTongChiTieu() { return tongChiTieu; }
    public void setTongChiTieu(BigDecimal tongChiTieu) { this.tongChiTieu = tongChiTieu; }
    public Long getMaHang() { return maHang; }
    public void setMaHang(Long maHang) { this.maHang = maHang; }
    public LocalDateTime getCapNhatLuc() { return capNhatLuc; }
    public void setCapNhatLuc(LocalDateTime capNhatLuc) { this.capNhatLuc = capNhatLuc; }
}
