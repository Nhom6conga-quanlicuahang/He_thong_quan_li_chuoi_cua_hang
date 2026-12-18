
package com.nhom6conga.foodchain.modules.store.dto;

import java.time.LocalDateTime;

public record BaoHongThietBiResponse(
        Long maBaoHong,
        Long maCuaHang,
        String maCuaHangCode,
        String tenCuaHang,
        Long maNguoiBaoHong,
        String tenDangNhapNguoiBaoHong,
        String tenThietBi,
        String viTri,
        String mucDo,
        String moTa,
        String ghiChu,
        String trangThai,
        LocalDateTime taoLuc,
        LocalDateTime xuLyLuc
) {
}
