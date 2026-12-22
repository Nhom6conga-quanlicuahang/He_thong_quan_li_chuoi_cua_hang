package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.modules.store.repository.CaLamViecRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.time.LocalDate;
import java.util.List;
import com.nhom6conga.foodchain.modules.store.dto.CaLamThucTeResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

@Controller
@RequestMapping("/admin/attendance/shifts")
public class AttendanceAdminController {
    private final CaLamViecRepository repository;
    public AttendanceAdminController(CaLamViecRepository repository) { this.repository = repository; }
    @GetMapping
    public String page(Authentication auth, Model model) { model.addAttribute("username",auth.getName()); return "admin/attendance"; }
    @GetMapping("/list")
    public ResponseEntity<List<CaLamThucTeResponse>> list(@RequestParam LocalDate tuNgay,@RequestParam LocalDate denNgay) {
        return ResponseEntity.ok(repository.danhSachTatCaCa(tuNgay,denNgay));
    }
    @PatchMapping("/{id}/backfill")
    public ResponseEntity<?> setBackfill(Authentication auth, @PathVariable Long id, @RequestBody Map<String,Object> body) {
        Object value = body.get("choPhep");
        String reason = body.get("lyDo") instanceof String s ? s.trim() : "";
        if (!(value instanceof Boolean allow) || reason.isBlank() || reason.length() > 500) return ResponseEntity.badRequest().body(Map.of("message", "Chọn mở/khóa và nhập lý do (tối đa 500 ký tự)."));
        int changed = repository.capQuyenChamBu(id, repository.layMaTaiKhoan(auth.getName()), allow, reason);
        if (changed == 0) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Map.of("message", allow ? "Đã mở chấm bù cho ca." : "Đã khóa chấm bù cho ca."));
    }
}
