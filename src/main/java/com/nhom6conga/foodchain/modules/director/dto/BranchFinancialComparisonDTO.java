
package com.nhom6conga.foodchain.modules.director.dto;

import java.math.BigDecimal;

public class BranchFinancialComparisonDTO {

    private Long maCuaHang;
    private String maCuaHangCode;
    private String tenCuaHang;

    private BigDecimal doanhThu = BigDecimal.ZERO;
    private BigDecimal giaVon = BigDecimal.ZERO;
    private BigDecimal chiPhi = BigDecimal.ZERO;

    private BigDecimal loiNhuanGop;
    private BigDecimal loiNhuanTamTinh;

    private Long soDongThieuGiaVon = 0L;

    public Long getMaCuaHang() {
        return maCuaHang;
    }

    public void setMaCuaHang(Long maCuaHang) {
        this.maCuaHang = maCuaHang;
    }

    public String getMaCuaHangCode() {
        return maCuaHangCode;
    }

    public void setMaCuaHangCode(String maCuaHangCode) {
        this.maCuaHangCode = maCuaHangCode;
    }

    public String getTenCuaHang() {
        return tenCuaHang;
    }

    public void setTenCuaHang(String tenCuaHang) {
        this.tenCuaHang = tenCuaHang;
    }

    public BigDecimal getDoanhThu() {
        return doanhThu;
    }

    public void setDoanhThu(BigDecimal doanhThu) {
        this.doanhThu = doanhThu;
    }

    public BigDecimal getGiaVon() {
        return giaVon;
    }

    public void setGiaVon(BigDecimal giaVon) {
        this.giaVon = giaVon;
    }

    public BigDecimal getChiPhi() {
        return chiPhi;
    }

    public void setChiPhi(BigDecimal chiPhi) {
        this.chiPhi = chiPhi;
    }

    public BigDecimal getLoiNhuanGop() {
        return loiNhuanGop;
    }

    public void setLoiNhuanGop(BigDecimal loiNhuanGop) {
        this.loiNhuanGop = loiNhuanGop;
    }

    public BigDecimal getLoiNhuanTamTinh() {
        return loiNhuanTamTinh;
    }

    public void setLoiNhuanTamTinh(BigDecimal loiNhuanTamTinh) {
        this.loiNhuanTamTinh = loiNhuanTamTinh;
    }

    public Long getSoDongThieuGiaVon() {
        return soDongThieuGiaVon;
    }

    public void setSoDongThieuGiaVon(Long soDongThieuGiaVon) {
        this.soDongThieuGiaVon = soDongThieuGiaVon;
    }
}
