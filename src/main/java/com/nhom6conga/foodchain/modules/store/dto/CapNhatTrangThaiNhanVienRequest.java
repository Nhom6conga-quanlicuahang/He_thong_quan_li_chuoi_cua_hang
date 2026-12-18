package com.nhom6conga.foodchain.modules.store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CapNhatTrangThaiNhanVienRequest(

        @NotBlank(message = "Trạng thái không được để trống")
        @Pattern(
                regexp = "DANG_LAM|TAM_NGHI|DA_NGHI",
                message = "Trạng thái nhân viên không hợp lệ"
        )
        String trangThai

) {
}