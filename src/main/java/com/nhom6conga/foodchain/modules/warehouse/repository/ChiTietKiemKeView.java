package com.nhom6conga.foodchain.modules.warehouse.repository;

import java.math.BigDecimal;

public interface ChiTietKiemKeView {
    Long getMaSanPham();
    String getMaSanPhamCode();
    String getTenSanPham();
    String getDonVi();
    String getMaLoCode();
    BigDecimal getSoLuongHeThong();
    BigDecimal getSoLuongThucTe();
    BigDecimal getChenhLech();
    String getLyDoChenhLech();
}
