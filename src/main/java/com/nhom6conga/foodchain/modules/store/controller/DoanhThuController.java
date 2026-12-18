
package com.nhom6conga.foodchain.modules.store.controller;

import com.nhom6conga.foodchain.modules.store.dto.DoanhThuResponse;
import com.nhom6conga.foodchain.modules.store.service.DoanhThuService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/store/revenue")
public class DoanhThuController {

    private final DoanhThuService doanhThuService;

    public DoanhThuController(
            DoanhThuService doanhThuService) {
        this.doanhThuService = doanhThuService;
    }

    @GetMapping
    public DoanhThuResponse thongKeDoanhThu(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tuNgay,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate denNgay,

            Authentication authentication) {

        // Chỉ quản lý cửa hàng được sử dụng chức năng này
        if (authentication == null
                || authentication.getAuthorities().stream()
                .noneMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_STORE_MANAGER"))) {

            throw new AccessDeniedException(
                    "Bạn không có quyền xem doanh thu cửa hàng."
            );
        }

        return doanhThuService.thongKeDoanhThu(
                authentication.getName(),
                tuNgay,
                denNgay
        );
    }
}
