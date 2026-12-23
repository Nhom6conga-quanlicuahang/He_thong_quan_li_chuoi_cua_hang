package com.nhom6conga.foodchain.modules.store.controller;

import com.nhom6conga.foodchain.modules.store.dto.TonKhoResponse;
import com.nhom6conga.foodchain.modules.store.dto.DeNghiNhapHangRequest;
import com.nhom6conga.foodchain.modules.store.service.TonKhoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/store/inventory")
@org.springframework.stereotype.Component("storeTonKhoController")
public class TonKhoController {

    private final TonKhoService tonKhoService;

    public TonKhoController(TonKhoService tonKhoService) {
        this.tonKhoService = tonKhoService;
    }

    @GetMapping
    public ResponseEntity<TonKhoResponse> layThongTinTonKho(
            Authentication authentication,

            @RequestParam(required = false) String tuKhoa,

            @RequestParam(defaultValue = "false")
            boolean chiCanhBao,

            @RequestParam(defaultValue = "30")
            int soNgayCanhBao
    ) {

        if (authentication == null
                || !authentication.getAuthorities().stream()
                .anyMatch(a ->
                        "ROLE_STORE_MANAGER".equals(a.getAuthority())
                )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bạn không có quyền truy cập chức năng này."
            );
        }

        TonKhoResponse response =
                tonKhoService.layThongTinTonKho(
                        authentication.getName(),
                        tuKhoa,
                        chiCanhBao,
                        soNgayCanhBao
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/purchase-request")
    public ResponseEntity<java.util.Map<String, String>> taoDeNghiNhap(
            Authentication authentication, @RequestBody DeNghiNhapHangRequest request) {
        if (authentication == null || authentication.getAuthorities().stream()
                .noneMatch(a -> "ROLE_STORE_MANAGER".equals(a.getAuthority()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Không có quyền gửi đề nghị nhập hàng.");
        }
        String code = tonKhoService.taoDeNghiNhap(authentication.getName(),
                request.maSanPham(), request.soLuong(), request.lyDo());
        return ResponseEntity.status(HttpStatus.CREATED).body(java.util.Map.of("soDeNghi", code));
    }
}
