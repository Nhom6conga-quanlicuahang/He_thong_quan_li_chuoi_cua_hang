package com.nhom6conga.foodchain.modules.director.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface RevenueByDayDTO {

    LocalDate getNgay();

    BigDecimal getTongDoanhThu();
}