package com.nhom6conga.foodchain.modules.customer.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "lich_su_diem")
public class LichSuDiem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_giao_dich_diem")
    private Long maGiaoDichDiem;

    @Column(name = "ma_khach_hang", nullable = false)
    private Long maKhachHang;

    @Column(name = "ma_hoa_don")
    private Long maHoaDon;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_giao_dich", nullable = false)
    private LoaiGiaoDich loaiGiaoDich;

    @Column(name = "diem_thay_doi", nullable = false, precision = 18, scale = 2)
    private BigDecimal diemThayDoi;

    @Column(name = "diem_con_lai", nullable = false, precision = 18, scale = 2)
    private BigDecimal diemConLai;

    @Column(name = "het_han_luc")
    private LocalDateTime hetHanLuc;

    @Column(name = "ghi_chu", length = 500)
    private String ghiChu;

    @Column(name = "tao_luc", nullable = false)
    private LocalDateTime taoLuc = LocalDateTime.now();

    public enum LoaiGiaoDich { TICH_DIEM, SU_DUNG, DIEU_CHINH_GIAM, HET_HAN, THU_HOI }

    public Long getMaGiaoDichDiem() { return maGiaoDichDiem; }
    public void setMaGiaoDichDiem(Long maGiaoDichDiem) { this.maGiaoDichDiem = maGiaoDichDiem; }
    public Long getMaKhachHang() { return maKhachHang; }
    public void setMaKhachHang(Long maKhachHang) { this.maKhachHang = maKhachHang; }
    public Long getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(Long maHoaDon) { this.maHoaDon = maHoaDon; }
    public LoaiGiaoDich getLoaiGiaoDich() { return loaiGiaoDich; }
    public void setLoaiGiaoDich(LoaiGiaoDich loaiGiaoDich) { this.loaiGiaoDich = loaiGiaoDich; }
    public BigDecimal getDiemThayDoi() { return diemThayDoi; }
    public void setDiemThayDoi(BigDecimal diemThayDoi) { this.diemThayDoi = diemThayDoi; }
    public BigDecimal getDiemConLai() { return diemConLai; }
    public void setDiemConLai(BigDecimal diemConLai) { this.diemConLai = diemConLai; }
    public LocalDateTime getHetHanLuc() { return hetHanLuc; }
    public void setHetHanLuc(LocalDateTime hetHanLuc) { this.hetHanLuc = hetHanLuc; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public LocalDateTime getTaoLuc() { return taoLuc; }
    public void setTaoLuc(LocalDateTime taoLuc) { this.taoLuc = taoLuc; }
}
