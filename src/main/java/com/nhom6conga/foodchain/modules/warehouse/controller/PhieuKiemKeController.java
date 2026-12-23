package com.nhom6conga.foodchain.modules.warehouse.controller;

import com.nhom6conga.foodchain.modules.warehouse.service.TonKhoService;
import com.nhom6conga.foodchain.modules.warehouse.repository.KhoRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.PhieuKiemKeRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.CtKiemKeRepository;
import com.nhom6conga.foodchain.modules.warehouse.service.PhieuKiemKeService;

import java.util.List;
import java.math.BigDecimal;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/warehouse/kiem-ke")
public class PhieuKiemKeController {

    private final PhieuKiemKeService phieuKiemKeService;
    private final KhoRepository khoRepository;
    private final PhieuKiemKeRepository phieuKiemKeRepository;
    private final CtKiemKeRepository ctKiemKeRepository;
    private final TonKhoService tonKhoService;

    public PhieuKiemKeController(
            PhieuKiemKeService phieuKiemKeService,
            KhoRepository khoRepository,
            PhieuKiemKeRepository phieuKiemKeRepository,
            CtKiemKeRepository ctKiemKeRepository,
            TonKhoService tonKhoService) {

        this.phieuKiemKeService = phieuKiemKeService;
        this.khoRepository = khoRepository;
        this.phieuKiemKeRepository = phieuKiemKeRepository;
        this.ctKiemKeRepository = ctKiemKeRepository;
        this.tonKhoService = tonKhoService;
    }

    // Lấy danh sách sản phẩm và tồn kho theo kho được chọn
    @GetMapping("/san-pham")
    @ResponseBody
    public List<Object[]> hienThiSanPhamTheoKho(
            @RequestParam Long maKho) {

        return tonKhoService.getChiTietTonKhoTheoKho(maKho);
    }

    // Hiển thị trang lập kế hoạch kiểm kê
    @GetMapping("/ke-hoach")
    public String hienThiForm(Model model) {
        model.addAttribute("dsKho", khoRepository.findAll());
        return "warehouse/lap-ke-hoach-kiem-ke";
    }

    // Tiếp nhận thông tin và lưu kế hoạch
    @PostMapping("/ke-hoach")
    public String lapKeHoach(
            @RequestParam Long maKho,
            @RequestParam String maNhanVienCode,
            @RequestParam(required = false) String ghiChu,
            Model model) {

        try {
            phieuKiemKeService.lapKeHoach(
                    maKho, maNhanVienCode, ghiChu);

            model.addAttribute("thongBao",
                    "Lập kế hoạch kiểm kê thành công!");

        } catch (IllegalArgumentException e) {
            model.addAttribute("loi", e.getMessage());
        }

        model.addAttribute("dsKho", khoRepository.findAll());

        return "warehouse/lap-ke-hoach-kiem-ke";
    }

    // Hiển thị danh sách kế hoạch kiểm kê
    @GetMapping("/danh-sach")
    public String hienThiDanhSach(Model model) {
        model.addAttribute(
            "dsPhieuKiemKe",
            phieuKiemKeRepository.findAllByOrderByNgayKiemKeDesc()
        );
        java.util.Map<Long, String> khoNames = new java.util.HashMap<>();
        khoRepository.findAll().forEach(k -> khoNames.put(k.getMaKho(), k.getTenKho()));
        model.addAttribute("khoNames", khoNames);

        return "warehouse/danh-sach-kiem-ke";
    }

    // Hiển thị chi tiết một phiếu kiểm kê
    @GetMapping("/chi-tiet/{maKiemKe}")
    public String hienThiChiTiet(
            @PathVariable Long maKiemKe,
            Model model) {

        var phieu = phieuKiemKeRepository.findById(maKiemKe);

        if (phieu.isEmpty()) {
            return "redirect:/warehouse/kiem-ke/danh-sach";
        }

        model.addAttribute("phieuKiemKe", phieu.get());
        String tenKho = khoRepository.findById(phieu.get().getMaKho())
                .map(k -> k.getTenKho())
                .orElse("Kho #" + phieu.get().getMaKho());
        model.addAttribute("tenKho", tenKho);

        model.addAttribute(
            "dsChiTiet",
            ctKiemKeRepository.findByMaKiemKe(maKiemKe)
        );
        model.addAttribute(
            "dsChiTietHienThi",
            ctKiemKeRepository.findChiTietHienThi(maKiemKe)
        );

        model.addAttribute(
            "dsSanPham",
            tonKhoService.getChiTietTonKhoTheoKho(phieu.get().getMaKho())
        );

        return "warehouse/chi-tiet-kiem-ke";
    }

    @GetMapping("/chi-tiet/{maKiemKe}/json")
    @ResponseBody
    public org.springframework.http.ResponseEntity<java.util.Map<String, Object>> chiTietJson(
            @PathVariable Long maKiemKe) {
        var phieuOpt = phieuKiemKeRepository.findById(maKiemKe);
        if (phieuOpt.isEmpty()) {
            return org.springframework.http.ResponseEntity.notFound().build();
        }
        var phieu = phieuOpt.get();
        String tenKho = khoRepository.findById(phieu.getMaKho())
                .map(k -> k.getTenKho())
                .orElse("Kho #" + phieu.getMaKho());
        java.util.Map<String, Object> res = new java.util.HashMap<>();
        res.put("soPhieu", phieu.getSoPhieu());
        res.put("tenKho", tenKho);
        res.put("ngayKiemKe", phieu.getNgayKiemKe() != null ? phieu.getNgayKiemKe().toString().replace("T", " ") : "—");
        res.put("trangThai", phieu.getTrangThai());
        res.put("ghiChu", phieu.getGhiChu());
        res.put("items", ctKiemKeRepository.findChiTietHienThi(maKiemKe));
        return org.springframework.http.ResponseEntity.ok(res);
    }

    // Tiếp nhận và lưu kết quả kiểm kê
    @PostMapping("/chi-tiet/{maKiemKe}/ket-qua")
    public String luuKetQua(
            @PathVariable Long maKiemKe,
            @RequestParam List<Long> maSanPham,
            @RequestParam List<String> maLoHang,
            @RequestParam List<BigDecimal> soLuongThucTe,
            @RequestParam(required = false) List<String> lyDoChenhLech,
            RedirectAttributes redirectAttributes) {

        try {
            phieuKiemKeService.luuKetQua(
                    maKiemKe,
                    maSanPham,
                    maLoHang,
                    soLuongThucTe,
                    lyDoChenhLech
            );

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Lưu kết quả kiểm kê thành công! Phiếu đang chờ duyệt."
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "loi",
                    e.getMessage()
            );
        }

        return "redirect:/warehouse/kiem-ke/chi-tiet/" + maKiemKe;
    }


    // Hiển thị danh sách phiếu đang chờ duyệt
    @GetMapping("/cho-duyet")
    public String hienThiDanhSachChoDuyet(Model model) {

        List<com.nhom6conga.foodchain.modules.warehouse.entity.PhieuKiemKe> dsChoDuyet =
                phieuKiemKeRepository.findAllByOrderByNgayKiemKeDesc()
                        .stream()
                        .filter(phieu -> "CHO_DUYET".equals(phieu.getTrangThai()))
                        .toList();

        model.addAttribute("dsPhieuKiemKe", dsChoDuyet);

        return "warehouse/danh-sach-cho-duyet";
    }

    // Xử lý duyệt phiếu kiểm kê
    @PostMapping("/chi-tiet/{maKiemKe}/duyet")
    public String duyetPhieu(
            @PathVariable Long maKiemKe,
            @RequestParam String maNhanVienCode,
            RedirectAttributes redirectAttributes) {

        try {
            phieuKiemKeService.duyetPhieu(maKiemKe, maNhanVienCode);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Duyệt phiếu kiểm kê thành công!"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("loi", e.getMessage());
        }

        return "redirect:/warehouse/kiem-ke/cho-duyet";
    }

    // Xử lý từ chối phiếu kiểm kê
    @PostMapping("/chi-tiet/{maKiemKe}/tu-choi")
    public String tuChoiPhieu(
            @PathVariable Long maKiemKe,
            @RequestParam String maNhanVienCode,
            RedirectAttributes redirectAttributes) {

        try {
            phieuKiemKeService.tuChoiPhieu(maKiemKe, maNhanVienCode);

            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    "Từ chối phiếu kiểm kê thành công!"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("loi", e.getMessage());
        }

        return "redirect:/warehouse/kiem-ke/cho-duyet";
    }

}
