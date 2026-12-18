package com.nhom6conga.foodchain.modules.store.dto;

import java.time.LocalDate;
import java.util.List;

public record PhanTichSanPhamResponse(
        Long maCuaHang,
        String maCuaHangCode,
        String tenCuaHang,
        LocalDate tuNgay,
        LocalDate denNgay,
        int tongSoSanPham,
        int soSanPhamCoPhatSinhBan,
        List<SanPhamBanHangResponse> sanPhamBanChay,
        List<SanPhamBanHangResponse> sanPhamBanCham
) {
}