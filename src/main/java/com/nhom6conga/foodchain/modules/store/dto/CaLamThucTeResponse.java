package com.nhom6conga.foodchain.modules.store.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CaLamThucTeResponse(
        Long maCaLam,
        Long maCa,
        String tenCa,
        Long maNhanVien,
        String maNhanVienCode,
        String hoTen,
        LocalDate ngayLam,
        BigDecimal tienDauCa,
        BigDecimal tienThucTe,
        BigDecimal tienKyVong,
        BigDecimal chenhLech,
        LocalDateTime batDauLuc,
        LocalDateTime ketThucLuc,
        String trangThai,
        boolean choPhepChamBu
) {}
