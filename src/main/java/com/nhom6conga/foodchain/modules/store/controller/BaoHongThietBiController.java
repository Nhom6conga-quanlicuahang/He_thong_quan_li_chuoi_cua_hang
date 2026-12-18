
package com.nhom6conga.foodchain.modules.store.controller;

import com.nhom6conga.foodchain.modules.store.dto.BaoHongThietBiRequest;
import com.nhom6conga.foodchain.modules.store.dto.BaoHongThietBiResponse;
import com.nhom6conga.foodchain.modules.store.service.BaoHongThietBiService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/store/equipment-reports")
public class BaoHongThietBiController {

    private final BaoHongThietBiService service;

    public BaoHongThietBiController(
            BaoHongThietBiService service) {
        this.service = service;
    }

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

    // POST /store/equipment-reports
    @PostMapping
    public ResponseEntity<BaoHongThietBiResponse> taoBaoHong(
            Authentication authentication,
            @RequestBody BaoHongThietBiRequest request) {

        kiemTraQuyen(authentication);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.taoBaoHong(
                        authentication.getName(),
                        request
                ));
    }

    // GET /store/equipment-reports
    @GetMapping
    public ResponseEntity<List<BaoHongThietBiResponse>> danhSach(
            Authentication authentication) {

        kiemTraQuyen(authentication);

        return ResponseEntity.ok(
                service.danhSach(authentication.getName())
        );
    }

    // GET /store/equipment-reports/{id}
    @GetMapping("/{id}")
    public ResponseEntity<BaoHongThietBiResponse> chiTiet(
            Authentication authentication,
            @PathVariable Long id) {

        kiemTraQuyen(authentication);

        return ResponseEntity.ok(
                service.chiTiet(authentication.getName(), id)
        );
    }

    // POST /store/equipment-reports/{id}/cancel
    @PostMapping("/{id}/cancel")
    public ResponseEntity<BaoHongThietBiResponse> huyBaoHong(
            Authentication authentication,
            @PathVariable Long id) {

        kiemTraQuyen(authentication);

        return ResponseEntity.ok(
                service.huyBaoHong(authentication.getName(), id)
        );
    }
}
