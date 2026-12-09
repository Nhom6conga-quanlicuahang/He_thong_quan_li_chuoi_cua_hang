
package com.nhom6conga.foodchain.modules.warehouse_staff.controller;

import com.nhom6conga.foodchain.modules.warehouse.entity.SanPham;
import com.nhom6conga.foodchain.modules.warehouse.service.SanPhamService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/warehouse-staff/quet-ma-vach")
public class QuetMaVachController {

    private final SanPhamService sanPhamService;

    public QuetMaVachController(SanPhamService sanPhamService) {
        this.sanPhamService = sanPhamService;
    }

    // Tra cứu thông tin sản phẩm bằng mã vạch
    @GetMapping
    public ResponseEntity<Map<String, Object>> traCuuMaVach(
            @RequestParam String maVach) {

        Map<String, Object> ketQua = new LinkedHashMap<>();

        try {
            SanPham sanPham =
                    sanPhamService.timSanPhamBangMaVach(maVach);

            ketQua.put("success", true);
            ketQua.put("message", "Tìm thấy sản phẩm.");
            ketQua.put("maSanPham", sanPham.getMaSanPham());
            ketQua.put("maVach", sanPham.getMaVach());
            ketQua.put("tenSanPham", sanPham.getTenSanPham());
            ketQua.put("mucTonToiThieu", sanPham.getMucTonToiThieu());
            ketQua.put("trangThai", sanPham.getTrangThai());
            ketQua.put("quanLyLo", sanPham.getQuanLyLo());
            ketQua.put("theoDoiHanSuDung",
                    sanPham.getTheoDoiHanSuDung());

            return ResponseEntity.ok(ketQua);

        } catch (RuntimeException e) {

            ketQua.put("success", false);
            ketQua.put("message", e.getMessage());

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(ketQua);
        }
    }
}
