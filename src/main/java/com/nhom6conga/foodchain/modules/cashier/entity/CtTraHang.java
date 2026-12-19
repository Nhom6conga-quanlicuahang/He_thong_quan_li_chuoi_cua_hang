package com.nhom6conga.foodchain.modules.cashier.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ct_tra_hang")
public class CtTraHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_ct_tra_hang")
    private Long maCtTraHang;

    @Column(name = "ma_tra_hang", nullable = false)
    private Long maTraHang;

    @Column(name = "ma_ct_hoa_don", nullable = false)
    private Long maCtHoaDon;

    @Column(name = "so_luong_tra", nullable = false, precision = 18, scale = 3)
    private BigDecimal soLuongTra;

    @Column(name = "tien_hoan", nullable = false, precision = 18, scale = 2)
    private BigDecimal tienHoan;

    public Long getMaCtTraHang() { return maCtTraHang; }
    public void setMaCtTraHang(Long maCtTraHang) { this.maCtTraHang = maCtTraHang; }
    public Long getMaTraHang() { return maTraHang; }
    public void setMaTraHang(Long maTraHang) { this.maTraHang = maTraHang; }
    public Long getMaCtHoaDon() { return maCtHoaDon; }
    public void setMaCtHoaDon(Long maCtHoaDon) { this.maCtHoaDon = maCtHoaDon; }
    public BigDecimal getSoLuongTra() { return soLuongTra; }
    public void setSoLuongTra(BigDecimal soLuongTra) { this.soLuongTra = soLuongTra; }
    public BigDecimal getTienHoan() { return tienHoan; }
    public void setTienHoan(BigDecimal tienHoan) { this.tienHoan = tienHoan; }
}
