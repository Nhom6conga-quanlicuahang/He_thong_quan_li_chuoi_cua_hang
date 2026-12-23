package com.nhom6conga.foodchain.modules.cashier.dto;

public record CustomerRegistrationRequest(
        String hoTen,
        String soDienThoai,
        String email,
        String tenDangNhap,
        String matKhau) {
}
