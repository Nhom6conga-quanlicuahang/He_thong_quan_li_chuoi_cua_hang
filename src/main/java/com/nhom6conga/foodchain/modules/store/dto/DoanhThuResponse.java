
package com.nhom6conga.foodchain.modules.store.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DoanhThuResponse(
        Long maCuaHang,
        String maCuaHangCode,
        String tenCuaHang,
        LocalDate tuNgay,
        LocalDate denNgay,
        long soHoaDon,
        BigDecimal tongTienHangSauGiam,
        BigDecimal tongTienHangTraDaDuyet,
        BigDecimal doanhThuBanHangThuan,
        BigDecimal tongTienDaThu,
        BigDecimal tongTienDaHoan,
        BigDecimal tienThucThuThuan
) {
}
