package com.nhom6conga.foodchain.modules.chain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Projection thông tin trả hàng/hoàn tiền của hóa đơn. */
public interface ChainOrderRefundDTO {
    String getSoPhieu();
    LocalDateTime getNgayTra();
    String getLyDo();
    BigDecimal getTongTienHoan();
    String getTrangThaiTraHang();
    BigDecimal getSoTienHoanThucTe();
    String getTrangThaiHoanTien();
    LocalDateTime getNgayHoan();
}
