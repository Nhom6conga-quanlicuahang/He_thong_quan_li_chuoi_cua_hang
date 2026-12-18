package com.nhom6conga.foodchain.modules.customer.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "hang_thanh_vien")
public class HangThanhVien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_hang")
    private Long maHang;

    @Column(name = "ma_hang_code", unique = true, nullable = false, length = 30)
    private String maHangCode;

    @Column(name = "ten_hang", nullable = false, length = 80)
    private String tenHang;

    @Column(name = "chi_tieu_toi_thieu", nullable = false, precision = 18, scale = 2)
    private BigDecimal chiTieuToiThieu = BigDecimal.ZERO;

    @Column(name = "quyen_loi", columnDefinition = "TEXT")
    private String quyenLoi;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThai trangThai = TrangThai.HOAT_DONG;

    @Column(name = "nguoi_tao", nullable = false)
    private Long nguoiTao;

    @Column(name = "nguoi_duyet")
    private Long nguoiDuyet;

    public enum TrangThai { HOAT_DONG, NGUNG }

    public Long getMaHang() { return maHang; }
    public void setMaHang(Long maHang) { this.maHang = maHang; }
    public String getMaHangCode() { return maHangCode; }
    public void setMaHangCode(String maHangCode) { this.maHangCode = maHangCode; }
    public String getTenHang() { return tenHang; }
    public void setTenHang(String tenHang) { this.tenHang = tenHang; }
    public BigDecimal getChiTieuToiThieu() { return chiTieuToiThieu; }
    public void setChiTieuToiThieu(BigDecimal chiTieuToiThieu) { this.chiTieuToiThieu = chiTieuToiThieu; }
    public String getQuyenLoi() { return quyenLoi; }
    public void setQuyenLoi(String quyenLoi) { this.quyenLoi = quyenLoi; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public Long getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(Long nguoiTao) { this.nguoiTao = nguoiTao; }
    public Long getNguoiDuyet() { return nguoiDuyet; }
    public void setNguoiDuyet(Long nguoiDuyet) { this.nguoiDuyet = nguoiDuyet; }
}
