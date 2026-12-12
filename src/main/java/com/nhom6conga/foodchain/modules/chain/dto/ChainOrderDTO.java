
package com.nhom6conga.foodchain.modules.chain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface ChainOrderDTO {

    Long getMaHoaDon();

    String getMaHoaDonCode();

    String getTenKhuVuc();

    String getTenCuaHang();

    String getTenNhanVien();

    String getTenKhachHang();

    LocalDateTime getNgayLap();

    BigDecimal getTongThanhToan();

    String getTrangThai();

    Long getSoMatHang();

    BigDecimal getTongSoLuong();

    BigDecimal getTienDaHoan();
}
