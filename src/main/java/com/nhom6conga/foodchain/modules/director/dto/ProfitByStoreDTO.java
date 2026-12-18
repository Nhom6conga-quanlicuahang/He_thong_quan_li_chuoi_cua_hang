
package com.nhom6conga.foodchain.modules.director.dto;

import java.math.BigDecimal;

public interface ProfitByStoreDTO {

    Long getMaCuaHang();

    String getTenCuaHang();

    BigDecimal getDoanhThu();

    BigDecimal getGiaVon();

    BigDecimal getLoiNhuanGop();

    BigDecimal getChiPhiThueMatBang();

    BigDecimal getChiPhiDienNuoc();

    BigDecimal getChiPhiKhac();

    BigDecimal getChiPhiHoatDong();

    BigDecimal getLoiNhuanTamTinh();

    Long getSoDongThieuGiaVon();
}
