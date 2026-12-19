
package com.nhom6conga.foodchain.modules.director.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ApprovalDTO(
        Long id,
        String loaiDeXuat,
        String maHienThi,
        String tieuDe,
        String noiDung,
        LocalDateTime taoLuc,
        String trangThai,
        String cuaHang,
        String nguoiDeXuat,
        BigDecimal soTien
) {
}
