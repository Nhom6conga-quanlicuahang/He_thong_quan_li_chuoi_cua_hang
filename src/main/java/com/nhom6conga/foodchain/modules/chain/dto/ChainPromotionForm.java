package com.nhom6conga.foodchain.modules.chain.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ChainPromotionForm {
    private String maKhuyenMaiCode;
    private String tenKhuyenMai;
    private String moTa;
    private String loaiGiam = "PHAN_TRAM";
    private BigDecimal giaTriGiam;
    private BigDecimal giamToiDa;
    private BigDecimal nganSach;
    private BigDecimal donToiThieu = BigDecimal.ZERO;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime batDau;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime ketThuc;

    private List<Long> maSanPhamList = new ArrayList<>();

    public String getMaKhuyenMaiCode() { return maKhuyenMaiCode; }
    public void setMaKhuyenMaiCode(String value) { this.maKhuyenMaiCode = value; }
    public String getTenKhuyenMai() { return tenKhuyenMai; }
    public void setTenKhuyenMai(String value) { this.tenKhuyenMai = value; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String value) { this.moTa = value; }
    public String getLoaiGiam() { return loaiGiam; }
    public void setLoaiGiam(String value) { this.loaiGiam = value; }
    public BigDecimal getGiaTriGiam() { return giaTriGiam; }
    public void setGiaTriGiam(BigDecimal value) { this.giaTriGiam = value; }
    public BigDecimal getGiamToiDa() { return giamToiDa; }
    public void setGiamToiDa(BigDecimal value) { this.giamToiDa = value; }
    public BigDecimal getNganSach() { return nganSach; }
    public void setNganSach(BigDecimal value) { this.nganSach = value; }
    public BigDecimal getDonToiThieu() { return donToiThieu; }
    public void setDonToiThieu(BigDecimal value) { this.donToiThieu = value; }
    public LocalDateTime getBatDau() { return batDau; }
    public void setBatDau(LocalDateTime value) { this.batDau = value; }
    public LocalDateTime getKetThuc() { return ketThuc; }
    public void setKetThuc(LocalDateTime value) { this.ketThuc = value; }
    public List<Long> getMaSanPhamList() { return maSanPhamList; }
    public void setMaSanPhamList(List<Long> value) { this.maSanPhamList = value == null ? new ArrayList<>() : value; }
}
