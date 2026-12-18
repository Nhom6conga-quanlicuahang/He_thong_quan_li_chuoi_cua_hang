package com.nhom6conga.foodchain.modules.store.controller;

import com.nhom6conga.foodchain.modules.store.dto.DeXuatVanHanhRequest;
import com.nhom6conga.foodchain.modules.store.dto.DeXuatVanHanhResponse;
import com.nhom6conga.foodchain.modules.store.service.DeXuatVanHanhService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/store/proposals")
public class DeXuatVanHanhController {

    private final DeXuatVanHanhService service;

    public DeXuatVanHanhController(
            DeXuatVanHanhService service) {
        this.service = service;
    }

    // Kiểm tra vai trò Store Manager.
    private void kiemTraQuyen(Authentication authentication) {

        boolean coQuyen = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_STORE_MANAGER".equals(
                                authority.getAuthority()
                        )
                );

        if (!coQuyen) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bạn không có quyền sử dụng chức năng này."
            );
        }
    }

    // POST /store/proposals
    @PostMapping
    public ResponseEntity<DeXuatVanHanhResponse> taoDeXuat(
            Authentication authentication,
            @RequestBody DeXuatVanHanhRequest request) {

        kiemTraQuyen(authentication);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.taoDeXuat(
                        authentication.getName(),
                        request
                ));
    }

    // GET /store/proposals
    @GetMapping
    public ResponseEntity<List<DeXuatVanHanhResponse>> danhSach(
            Authentication authentication) {

        kiemTraQuyen(authentication);

        return ResponseEntity.ok(
                service.danhSach(authentication.getName())
        );
    }

    // GET /store/proposals/{id}
    @GetMapping("/{id}")
    public ResponseEntity<DeXuatVanHanhResponse> chiTiet(
            Authentication authentication,
            @PathVariable Long id) {

        kiemTraQuyen(authentication);

        return ResponseEntity.ok(
                service.chiTiet(authentication.getName(), id)
        );
    }

    // POST /store/proposals/{id}/cancel
    @PostMapping("/{id}/cancel")
    public ResponseEntity<DeXuatVanHanhResponse> huyDeXuat(
            Authentication authentication,
            @PathVariable Long id) {

        kiemTraQuyen(authentication);

        return ResponseEntity.ok(
                service.huyDeXuat(authentication.getName(), id)
        );
    }
}