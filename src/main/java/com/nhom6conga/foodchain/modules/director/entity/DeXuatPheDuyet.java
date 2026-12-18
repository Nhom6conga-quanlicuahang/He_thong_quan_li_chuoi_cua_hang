
package com.nhom6conga.foodchain.modules.director.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "de_xuat_phe_duyet")
public class DeXuatPheDuyet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_de_xuat")
    private Long maDeXuat;

    @Column(name = "loai_de_xuat", nullable = false, length = 80)
    private String loaiDeXuat;

    @Column(name = "bang_tham_chieu", nullable = false, length = 80)
    private String bangThamChieu;

    @Column(name = "ma_ban_ghi", nullable = false)
    private Long maBanGhi;

    // FK tới tai_khoan
    @Column(name = "ma_nguoi_de_xuat", nullable = false)
    private Long maNguoiDeXuat;

    // FK tới tai_khoan, có thể null khi chưa được xử lý
    @Column(name = "ma_nguoi_phe_duyet")
    private Long maNguoiPheDuyet;

    @Column(name = "noi_dung", nullable = false, columnDefinition = "TEXT")
    private String noiDung;

    @Column(name = "trang_thai", nullable = false, length = 20)
    private String trangThai = "CHO_DUYET";

    @Column(name = "tao_luc", nullable = false)
    private LocalDateTime taoLuc;

    @Column(name = "xu_ly_luc")
    private LocalDateTime xuLyLuc;

    protected DeXuatPheDuyet() {
    }

    @PrePersist
    protected void onCreate() {
        if (taoLuc == null) {
            taoLuc = LocalDateTime.now();
        }
        if (trangThai == null) {
            trangThai = "CHO_DUYET";
        }
    }

    public Long getMaDeXuat() {
        return maDeXuat;
    }

    public String getLoaiDeXuat() {
        return loaiDeXuat;
    }

    public void setLoaiDeXuat(String loaiDeXuat) {
        this.loaiDeXuat = loaiDeXuat;
    }

    public String getBangThamChieu() {
        return bangThamChieu;
    }

    public void setBangThamChieu(String bangThamChieu) {
        this.bangThamChieu = bangThamChieu;
    }

    public Long getMaBanGhi() {
        return maBanGhi;
    }

    public void setMaBanGhi(Long maBanGhi) {
        this.maBanGhi = maBanGhi;
    }

    public Long getMaNguoiDeXuat() {
        return maNguoiDeXuat;
    }

    public void setMaNguoiDeXuat(Long maNguoiDeXuat) {
        this.maNguoiDeXuat = maNguoiDeXuat;
    }

    public Long getMaNguoiPheDuyet() {
        return maNguoiPheDuyet;
    }

    public void setMaNguoiPheDuyet(Long maNguoiPheDuyet) {
        this.maNguoiPheDuyet = maNguoiPheDuyet;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getTaoLuc() {
        return taoLuc;
    }

    public void setTaoLuc(LocalDateTime taoLuc) {
        this.taoLuc = taoLuc;
    }

    public LocalDateTime getXuLyLuc() {
        return xuLyLuc;
    }

    public void setXuLyLuc(LocalDateTime xuLyLuc) {
        this.xuLyLuc = xuLyLuc;
    }
}
