package com.nhom6conga.foodchain.modules.chain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Projection thông tin chung của hóa đơn dùng cho modal chi tiết đơn hàng. */
public interface ChainOrderDetailDTO {
    Long getMaHoaDon();
    String getMaHoaDonCode();
    LocalDateTime getNgayLap();
    String getTrangThai();
    String getTenKhuVuc();
    String getTenCuaHang();
    String getDiaChiCuaHang();
    String getTenNhanVien();
    String getTenKhachHang();
    String getSoDienThoaiKhachHang();
    BigDecimal getTongTienHang();
    BigDecimal getTienGiam();
    BigDecimal getDiemSuDung();
    BigDecimal getTongThanhToan();
    String getGhiChu();
    BigDecimal getTienDaHoan();
}
