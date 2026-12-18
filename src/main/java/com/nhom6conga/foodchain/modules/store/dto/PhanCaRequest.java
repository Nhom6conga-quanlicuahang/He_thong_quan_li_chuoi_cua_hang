package com.nhom6conga.foodchain.modules.store.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PhanCaRequest(
        Long maCa,
        Long maNhanVien,
        LocalDate ngayLam,
        BigDecimal tienDauCa
) {}