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

    @GetMapping("/assignment-employees")
    public ResponseEntity<List<NhanVienPhanCaOption>> danhSachNhanVienPhanCa(Authentication auth) {
        return ResponseEntity.ok(service.danhSachNhanVienPhanCa(layUsername(auth)));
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

    @GetMapping("/my-assignments")
    public ResponseEntity<List<CaLamThucTeResponse>> caCuaToi(Authentication auth,
            @RequestParam LocalDate tuNgay, @RequestParam LocalDate denNgay) {
        return ResponseEntity.ok(service.danhSachCaCuaNhanVien(auth.getName(), tuNgay, denNgay));
    }

    @PatchMapping("/my-assignments/{maCaLam}/start")
    public ResponseEntity<?> batDauCa(
            Authentication auth,
            @PathVariable Long maCaLam) {

        service.batDauCaCuaNhanVien(auth.getName(), maCaLam);

        return ResponseEntity.ok(
                Map.of("message", "Đã ghi nhận bắt đầu ca.")
        );
    }

    @PatchMapping("/my-assignments/{maCaLam}/finish")
    public ResponseEntity<?> ketThucCa(
            Authentication auth,
            @PathVariable Long maCaLam) {

        service.ketThucCaCuaNhanVien(auth.getName(), maCaLam);

        return ResponseEntity.ok(
                Map.of("message", "Đã ghi nhận kết thúc ca.")
        );
    }

    @PatchMapping("/assignments/{maCaLam}/start-time")
    public ResponseEntity<?> suaGioVao(Authentication auth,
            @PathVariable Long maCaLam, @RequestBody CapNhatGioCongRequest request) {
        service.suaGioVao(layUsername(auth), maCaLam, request);
        return ResponseEntity.ok(Map.of("message", "Đã cập nhật giờ vào và lưu lý do."));
    }

    @PatchMapping("/assignments/{maCaLam}/end-time")
    public ResponseEntity<?> suaGioRa(Authentication auth,
            @PathVariable Long maCaLam, @RequestBody CapNhatGioCongRequest request) {
        service.suaGioRa(layUsername(auth), maCaLam, request);
        return ResponseEntity.ok(Map.of("message", "Đã cập nhật giờ ra và lưu lý do."));
    }

    @PostMapping("/my-assignments/{maCaLam}/time-requests")
    public ResponseEntity<?> yeuCauSuaCong(Authentication auth, @PathVariable Long maCaLam,
            @RequestBody YeuCauChinhCongRequest request) {
        service.yeuCauChinhCong(auth.getName(), maCaLam, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Đã gửi yêu cầu chỉnh công cho quản lý."));
    }

    @GetMapping("/time-requests")
    public ResponseEntity<?> danhSachYeuCau(Authentication auth) {
        return ResponseEntity.ok(service.yeuCauChoDuyet(layUsername(auth)));
    }

    @PatchMapping("/time-requests/{id}")
    public ResponseEntity<?> xuLyYeuCau(Authentication auth, @PathVariable Long id,
            @RequestBody Map<String,String> body) {
        service.xuLyYeuCau(layUsername(auth), id, "DA_DUYET".equals(body.get("trangThai")), body.get("ghiChu"));
        return ResponseEntity.ok(Map.of("message", "Đã xử lý yêu cầu chỉnh công."));
    }

    @PutMapping("/time-requests/{id}")
    public ResponseEntity<?> suaDeXuatCong(Authentication auth, @PathVariable Long id,
            @RequestBody YeuCauChinhCongRequest request) {
        service.suaDeXuatCong(layUsername(auth), id, request);
        return ResponseEntity.ok(Map.of("message", "Đã cập nhật giờ đề xuất và lý do."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> xuLyLoi(
            IllegalArgumentException ex) {

        return ResponseEntity.badRequest().body(
                Map.of("message", ex.getMessage())
        );
    }
}
