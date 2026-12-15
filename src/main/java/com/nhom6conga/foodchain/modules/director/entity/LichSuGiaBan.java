package com.nhom6conga.foodchain.modules.director.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "lich_su_gia_ban")
public class LichSuGiaBan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_lich_su_gia")
    private Long maLichSuGia;

    // FK tới san_pham; chỉ lưu ID, dùng Entity SanPham của module warehouse khi cần.
    @Column(name = "ma_san_pham", nullable = false)
    private Long maSanPham;

    @Column(name = "gia_cu", nullable = false, precision = 18, scale = 2)
    private BigDecimal giaCu;

    @Column(name = "gia_moi", nullable = false, precision = 18, scale = 2)
    private BigDecimal giaMoi;

    @Column(name = "hieu_luc_tu", nullable = false)
    private LocalDateTime hieuLucTu;

    @Column(name = "ly_do", length = 500)
    private String lyDo;

    @Column(name = "tao_boi", nullable = false)
    private Long taoBoi;

    @Column(name = "phe_duyet_boi")
    private Long pheDuyetBoi;

    @Column(name = "trang_thai", nullable = false)
    private String trangThai;

    @Column(name = "tao_luc", nullable = false, insertable = false, updatable = false)
    private LocalDateTime taoLuc;

    protected LichSuGiaBan() {}

    public Long getMaLichSuGia() { return maLichSuGia; }
    public Long getMaSanPham() { return maSanPham; }
    public void setMaSanPham(Long value) { this.maSanPham = value; }
    public BigDecimal getGiaCu() { return giaCu; }
    public void setGiaCu(BigDecimal value) { this.giaCu = value; }
    public BigDecimal getGiaMoi() { return giaMoi; }
    public void setGiaMoi(BigDecimal value) { this.giaMoi = value; }
    public LocalDateTime getHieuLucTu() { return hieuLucTu; }
    public void setHieuLucTu(LocalDateTime value) { this.hieuLucTu = value; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String value) { this.lyDo = value; }
    public Long getTaoBoi() { return taoBoi; }
    public void setTaoBoi(Long value) { this.taoBoi = value; }
    public Long getPheDuyetBoi() { return pheDuyetBoi; }
    public void setPheDuyetBoi(Long value) { this.pheDuyetBoi = value; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String value) { this.trangThai = value; }
    public LocalDateTime getTaoLuc() { return taoLuc; }
}
