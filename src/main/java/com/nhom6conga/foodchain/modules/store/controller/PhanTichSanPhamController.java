package com.nhom6conga.foodchain.modules.store.controller;

import com.nhom6conga.foodchain.modules.store.dto.PhanTichSanPhamResponse;
import com.nhom6conga.foodchain.modules.store.service.PhanTichSanPhamService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/store/products")
public class PhanTichSanPhamController {

    private final PhanTichSanPhamService service;

    public PhanTichSanPhamController(
            PhanTichSanPhamService service) {
        this.service = service;
    }

    @GetMapping("/sales-analysis")
    public PhanTichSanPhamResponse phanTichSanPham(
            Authentication authentication,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tuNgay,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate denNgay,

            @RequestParam(defaultValue = "10")
            int soLuongHienThi
    ) {

        if (authentication == null
                || !authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_STORE_MANAGER"))) {
            throw new AccessDeniedException(
                    "Bạn không có quyền truy cập chức năng này."
            );
        }

        return service.phanTich(
                authentication.getName(),
                tuNgay,
                denNgay,
                soLuongHienThi
        );
    }
}