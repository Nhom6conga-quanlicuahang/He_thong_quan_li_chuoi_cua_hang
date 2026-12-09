
package com.nhom6conga.foodchain.modules.director.dto;

import java.math.BigDecimal;

public interface SupplierDebtSummaryDTO {
    Long getMaNhaCungCap();
    String getMaNccCode();
    String getTenNhaCungCap();
    BigDecimal getTongPhaiTra();
    BigDecimal getDaThanhToan();
    BigDecimal getConPhaiTra();
    Long getSoPhieuNhap();
    Long getSoKhoanNo();
}
