
package com.nhom6conga.foodchain.modules.chain.dto;

import java.math.BigDecimal;

public interface ChainProfitDTO {

    Long getMaCuaHang();

    String getTenKhuVuc();

    String getTenCuaHang();

    BigDecimal getDoanhThu();

    BigDecimal getGiaVon();

    BigDecimal getChiPhiThueMatBang();

    BigDecimal getChiPhiDienNuoc();

    BigDecimal getChiPhiKhac();

    BigDecimal getChiPhiHoatDong();

    BigDecimal getLoiNhuanGop();

    BigDecimal getLoiNhuanTamTinh();

    Long getSoDongThieuGiaVon();
}
