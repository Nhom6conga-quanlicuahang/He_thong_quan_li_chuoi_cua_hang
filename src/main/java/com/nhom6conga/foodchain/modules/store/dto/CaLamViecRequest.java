package com.nhom6conga.foodchain.modules.store.dto;

import java.time.LocalTime;

public record CaLamViecRequest(
        String tenCa,
        LocalTime gioBatDau,
        LocalTime gioKetThuc
) {}