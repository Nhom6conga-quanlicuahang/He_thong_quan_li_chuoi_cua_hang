package com.nhom6conga.foodchain.modules.store.controller;

import com.nhom6conga.foodchain.modules.store.dto.*;
import com.nhom6conga.foodchain.modules.store.service.CaLamViecService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/store/shifts")
public class CaLamViecController {

    private final CaLamViecService service;

    public CaLamViecController(CaLamViecService service) {
        this.service = service;
    }

    private String layUsername(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()
                || auth.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority()
                        .equals("ROLE_STORE_MANAGER"))) {
            throw new AccessDeniedException(
                    "Bạn không có quyền quản lý ca làm việc."
            );
        }

        return auth.getName();
    }

    @GetMapping
    public ResponseEntity<List<CaLamViecResponse>> danhSachCa(
            Authentication auth) {

        return ResponseEntity.ok(
                service.danhSachCa(layUsername(auth))
        );
    }

    @PostMapping
    public ResponseEntity<?> themCa(
            Authentication auth,
            @RequestBody CaLamViecRequest request) {

        service.themCa(layUsername(auth), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Tạo ca thành công."));
    }

    @PutMapping("/{maCa}")
    public ResponseEntity<?> capNhatCa(
            Authentication auth,
            @PathVariable Long maCa,
            @RequestBody CaLamViecRequest request) {

        service.capNhatCa(layUsername(auth), maCa, request);

        return ResponseEntity.ok(
                Map.of("message", "Cập nhật ca thành công.")
        );
    }

    @PatchMapping("/{maCa}/status")
    public ResponseEntity<?> capNhatTrangThai(
            Authentication auth,
            @PathVariable Long maCa,
            @RequestBody Map<String, String> body) {

        service.capNhatTrangThaiCa(
                layUsername(auth),
                maCa,
                body.get("trangThai")
        );

        return ResponseEntity.ok(
                Map.of("message", "Cập nhật trạng thái ca thành công.")
        );
    }

    @PostMapping("/assignments")
    public ResponseEntity<?> phanCa(
            Authentication auth,
            @RequestBody PhanCaRequest request) {

        service.phanCa(layUsername(auth), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Phân ca thành công."));
    }

    @GetMapping("/assignments")
    public ResponseEntity<List<CaLamThucTeResponse>> danhSachPhanCa(
            Authentication auth,
            @RequestParam LocalDate tuNgay,
            @RequestParam LocalDate denNgay) {

        return ResponseEntity.ok(
                service.danhSachPhanCa(
                        layUsername(auth), tuNgay, denNgay
                )
        );
    }

    @PatchMapping("/assignments/{maCaLam}/start")
    public ResponseEntity<?> batDauCa(
            Authentication auth,
            @PathVariable Long maCaLam) {

        service.batDauCa(layUsername(auth), maCaLam);

        return ResponseEntity.ok(
                Map.of("message", "Đã ghi nhận bắt đầu ca.")
        );
    }

    @PatchMapping("/assignments/{maCaLam}/finish")
    public ResponseEntity<?> ketThucCa(
            Authentication auth,
            @PathVariable Long maCaLam) {

        service.ketThucCa(layUsername(auth), maCaLam);

        return ResponseEntity.ok(
                Map.of("message", "Đã ghi nhận kết thúc ca.")
        );
    }

    @PatchMapping("/assignments/{maCaLam}/close")
    public ResponseEntity<?> dongCa(
            Authentication auth,
            @PathVariable Long maCaLam) {

        service.dongCa(layUsername(auth), maCaLam);

        return ResponseEntity.ok(
                Map.of("message", "Quản lý đã xác nhận đóng ca.")
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> xuLyLoi(
            IllegalArgumentException ex) {

        return ResponseEntity.badRequest().body(
                Map.of("message", ex.getMessage())
        );
    }
}