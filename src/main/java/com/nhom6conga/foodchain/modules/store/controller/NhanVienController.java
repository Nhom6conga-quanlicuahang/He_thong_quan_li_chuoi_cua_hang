package com.nhom6conga.foodchain.modules.store.controller;

import com.nhom6conga.foodchain.modules.store.dto.CapNhatTrangThaiNhanVienRequest;
import com.nhom6conga.foodchain.modules.store.dto.NhanVienRequest;
import com.nhom6conga.foodchain.modules.store.dto.NhanVienResponse;
import com.nhom6conga.foodchain.modules.store.service.NhanVienStoreService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/store/employees")
public class NhanVienController {

    private final NhanVienStoreService nhanVienService;

    public NhanVienController(
            NhanVienStoreService nhanVienService) {
        this.nhanVienService = nhanVienService;
    }

    // Kiểm tra quyền quản lý cửa hàng.
    private String layTenDangNhap(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getAuthorities().stream()
                .noneMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_STORE_MANAGER"))) {

            throw new AccessDeniedException(
                    "Bạn không có quyền quản lý nhân viên cửa hàng."
            );
        }

        return authentication.getName();
    }

    // 1. Xem danh sách hoặc tìm kiếm nhân viên.
    @GetMapping
    public List<NhanVienResponse> layDanhSach(
            Authentication authentication,
            @RequestParam(required = false) String tuKhoa) {

        return nhanVienService.layDanhSach(
                layTenDangNhap(authentication),
                tuKhoa
        );
    }

    // 2. Xem chi tiết nhân viên.
    @GetMapping("/{id}")
    public NhanVienResponse layChiTiet(
            @PathVariable Long id,
            Authentication authentication) {

        return nhanVienService.layChiTiet(
                layTenDangNhap(authentication),
                id
        );
    }

    // 3. Thêm nhân viên mới.
    @PostMapping
    public ResponseEntity<NhanVienResponse> themNhanVien(
            @Valid @RequestBody NhanVienRequest request,
            Authentication authentication) {

        NhanVienResponse response =
                nhanVienService.themNhanVien(
                        layTenDangNhap(authentication),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 4. Cập nhật thông tin nhân viên.
    @PutMapping("/{id}")
    public NhanVienResponse capNhatNhanVien(
            @PathVariable Long id,
            @Valid @RequestBody NhanVienRequest request,
            Authentication authentication) {

        return nhanVienService.capNhatNhanVien(
                layTenDangNhap(authentication),
                id,
                request
        );
    }

    // 5. Cập nhật trạng thái nhân viên.
    @PatchMapping("/{id}/status")
    public NhanVienResponse capNhatTrangThai(
            @PathVariable Long id,
            @Valid @RequestBody CapNhatTrangThaiNhanVienRequest request,
            Authentication authentication) {

        return nhanVienService.capNhatTrangThai(
                layTenDangNhap(authentication),
                id,
                request.trangThai()
        );
    }

    // Xử lý lỗi không tìm thấy nhân viên.
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> xuLyKhongTimThay(
            EntityNotFoundException exception) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", exception.getMessage()));
    }

    // Xử lý lỗi dữ liệu không hợp lệ.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> xuLyDuLieuKhongHopLe(
            IllegalArgumentException exception) {

        return ResponseEntity
                .badRequest()
                .body(Map.of("message", exception.getMessage()));
    }

    // Xử lý lỗi phân quyền.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> xuLyKhongCoQuyen(
            AccessDeniedException exception) {

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", exception.getMessage()));
    }

    // Xử lý lỗi trạng thái nghiệp vụ.
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> xuLyTrangThai(
            IllegalStateException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("message", exception.getMessage()));
    }
}