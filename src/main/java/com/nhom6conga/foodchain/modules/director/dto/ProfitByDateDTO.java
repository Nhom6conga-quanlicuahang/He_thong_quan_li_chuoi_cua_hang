package com.nhom6conga.foodchain.modules.director.dto;

import java.math.BigDecimal;

public interface ProfitByDateDTO {

    String getNgay();

    BigDecimal getDoanhThu();

    BigDecimal getGiaVon();

    BigDecimal getLoiNhuanGop();

    Long getSoDongThieuGiaVon();
}