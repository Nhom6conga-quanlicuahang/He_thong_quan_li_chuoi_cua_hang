package com.nhom6conga.foodchain.modules.chain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Projection thông tin thanh toán của hóa đơn. */
public interface ChainOrderPaymentDTO {
    String getPhuongThuc();
    BigDecimal getSoTien();
    String getTrangThai();
    String getMaGiaoDichNganHang();
    LocalDateTime getXacNhanLuc();
}
