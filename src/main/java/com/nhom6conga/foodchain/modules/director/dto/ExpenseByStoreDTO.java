
package com.nhom6conga.foodchain.modules.director.dto;

import java.math.BigDecimal;

public interface ExpenseByStoreDTO {

    Long getMaCuaHang();

    String getTenCuaHang();

    BigDecimal getChiNhaCungCap();

    BigDecimal getChiPhiHoatDong();

    BigDecimal getHoanTien();

    BigDecimal getChiKhac();

    BigDecimal getTongChi();

    Long getSoPhieuChi();
}
