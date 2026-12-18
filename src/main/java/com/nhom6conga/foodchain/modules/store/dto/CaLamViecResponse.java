package com.nhom6conga.foodchain.modules.store.dto;

import java.time.LocalTime;

public record CaLamViecResponse(
        Long maCa,
        Long maCuaHang,
        String tenCa,
        LocalTime gioBatDau,
        LocalTime gioKetThuc,
        String trangThai
) {}