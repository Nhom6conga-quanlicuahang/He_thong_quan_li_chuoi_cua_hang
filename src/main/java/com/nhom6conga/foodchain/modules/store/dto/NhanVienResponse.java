package com.nhom6conga.foodchain.modules.store.dto;

import java.time.LocalDate;

public record NhanVienResponse(
        Long maNhanVien,
        Long maCuaHang,
        String maNhanVienCode,
        String hoTen,
        LocalDate ngaySinh,
        String gioiTinh,
        String soDienThoai,
        String email,
        String diaChi,
        LocalDate ngayVaoLam,
        String trangThai
) {
}