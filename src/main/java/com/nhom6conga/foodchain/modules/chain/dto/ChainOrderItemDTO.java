package com.nhom6conga.foodchain.modules.chain.dto;

import java.math.BigDecimal;

/** Projection từng mặt hàng trong hóa đơn. */
public interface ChainOrderItemDTO {
    String getTenSanPham();
    String getDonVi();
    BigDecimal getSoLuong();
    BigDecimal getDonGia();
    BigDecimal getTienGiam();
    BigDecimal getThanhTien();
}
