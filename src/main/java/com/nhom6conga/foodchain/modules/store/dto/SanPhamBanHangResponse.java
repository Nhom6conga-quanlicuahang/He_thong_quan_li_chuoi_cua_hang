package com.nhom6conga.foodchain.modules.store.dto;

import java.math.BigDecimal;

public record SanPhamBanHangResponse(
        Long maSanPham,
        String maSanPhamCode,
        String tenSanPham,
        BigDecimal soLuongBan,
        BigDecimal soLuongTra,
        BigDecimal soLuongBanThuan
) {
}