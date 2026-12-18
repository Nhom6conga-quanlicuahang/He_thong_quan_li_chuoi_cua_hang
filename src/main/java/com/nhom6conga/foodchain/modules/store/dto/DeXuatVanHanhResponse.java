package com.nhom6conga.foodchain.modules.store.dto;

import java.time.LocalDateTime;

public record DeXuatVanHanhResponse(
        Long maDeXuat,
        String loaiDeXuat,
        Long maCuaHang,
        String maCuaHangCode,
        String tenCuaHang,
        Long maNguoiDeXuat,
        String tenDangNhapNguoiDeXuat,
        Long maNguoiPheDuyet,
        String tenDangNhapNguoiPheDuyet,
        String noiDung,
        String trangThai,
        LocalDateTime taoLuc,
        LocalDateTime xuLyLuc
) {
}