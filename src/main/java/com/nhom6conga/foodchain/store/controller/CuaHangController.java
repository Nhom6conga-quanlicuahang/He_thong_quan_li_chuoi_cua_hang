package com.nhom6conga.foodchain.store.controller;

import com.nhom6conga.foodchain.store.entity.CuaHang;
import com.nhom6conga.foodchain.store.service.CuaHangService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.beans.PropertyEditorSupport;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
@RequestMapping("/cua-hang")
public class CuaHangController {

    // Tên attribute dùng chung cho thông báo (cả Model lẫn flash attribute)
    private static final String THONG_BAO_THANH_CONG = "thongBaoThanhCong";
    private static final String THONG_BAO_LOI = "thongBaoLoi";

    // Đường dẫn chuyển hướng về trang danh sách
    private static final String REDIRECT_DANH_SACH = "redirect:/cua-hang";

    private final CuaHangService cuaHangService;

    // Constructor injection
    public CuaHangController(CuaHangService cuaHangService) {
        this.cuaHangService = cuaHangService;
    }

    // ===================== Cấu hình chung =====================

    /** Cung cấp danh sách trạng thái cho mọi view (dùng cho ô chọn / bộ lọc). */
    @ModelAttribute("danhSachTrangThai")
    public CuaHang.TrangThai[] danhSachTrangThai() {
        return CuaHang.TrangThai.values();
    }

    /**
     * Chuyển chuỗi yyyy-MM-dd (từ input type="date") thành LocalDate khi gắn dữ liệu form.
     * Chuỗi rỗng được hiểu là null (ngày khai trương không bắt buộc).
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(LocalDate.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.isBlank()) {
                    setValue(null);
                    return;
                }
                try {
                    setValue(LocalDate.parse(text.trim()));
                } catch (DateTimeParseException e) {
                    throw new IllegalArgumentException("Ngày không hợp lệ: " + text, e);
                }
            }
        });
    }

    // ===================== Xem danh sách / chi tiết =====================

    /** GET /cua-hang : hiển thị toàn bộ danh sách cửa hàng. */
    @GetMapping
    public String hienThiDanhSach(Model model) {
        model.addAttribute("danhSachCuaHang", cuaHangService.layDanhSach());
        return "store/danh-sach";
    }

    /** GET /cua-hang/{id} : xem chi tiết một cửa hàng. */
    @GetMapping("/{id}")
    public String xemChiTiet(@PathVariable Long id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("cuaHang", cuaHangService.timTheoId(id));
            return "store/chi-tiet";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute(THONG_BAO_LOI, e.getMessage());
            return REDIRECT_DANH_SACH;
        }
    }

    // ===================== Tìm kiếm / lọc =====================

    /** GET /cua-hang/tim-kiem?tuKhoa=... : tìm theo tên hoặc mã cửa hàng. */
    @GetMapping("/tim-kiem")
    public String timKiem(@RequestParam(required = false) String tuKhoa, Model model) {
        model.addAttribute("danhSachCuaHang", cuaHangService.timKiem(tuKhoa));
        model.addAttribute("tuKhoa", tuKhoa); // giữ lại từ khóa trên ô tìm kiếm
        return "store/danh-sach";
    }

    /** GET /cua-hang/loc?trangThai=HOAT_DONG : lọc theo trạng thái. */
    @GetMapping("/loc")
    public String locTheoTrangThai(@RequestParam(required = false) String trangThai, Model model) {
        // Không chọn trạng thái: hiển thị tất cả
        if (trangThai == null || trangThai.isBlank()) {
            return REDIRECT_DANH_SACH;
        }

        CuaHang.TrangThai trangThaiLoc;
        try {
            trangThaiLoc = CuaHang.TrangThai.valueOf(trangThai.trim());
        } catch (IllegalArgumentException e) {
            // Giá trị lạ trên URL: báo lỗi và hiển thị toàn bộ danh sách
            model.addAttribute(THONG_BAO_LOI, "Trạng thái không hợp lệ: " + trangThai);
            model.addAttribute("danhSachCuaHang", cuaHangService.layDanhSach());
            return "store/danh-sach";
        }

        List<CuaHang> ketQua = cuaHangService.locTheoTrangThai(trangThaiLoc);
        model.addAttribute("danhSachCuaHang", ketQua);
        model.addAttribute("trangThaiDangChon", trangThaiLoc); // giữ lại lựa chọn trên bộ lọc
        return "store/danh-sach";
    }

    // ===================== Thêm =====================

    /** GET /cua-hang/them : hiển thị form thêm (đối tượng rỗng để gắn vào form). */
    @GetMapping("/them")
    public String hienThiFormThem(Model model) {
        model.addAttribute("cuaHang", new CuaHang());
        return "store/them";
    }

    /** POST /cua-hang/them : xử lý thêm cửa hàng. */
    @PostMapping("/them")
    public String xuLyThem(@ModelAttribute("cuaHang") CuaHang cuaHang,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        // Dữ liệu form sai định dạng (ví dụ mã khu vực không phải số)
        if (bindingResult.hasErrors()) {
            model.addAttribute(THONG_BAO_LOI, "Dữ liệu nhập không hợp lệ, vui lòng kiểm tra lại");
            return "store/them";
        }

        try {
            CuaHang daLuu = cuaHangService.them(cuaHang);
            redirectAttributes.addFlashAttribute(THONG_BAO_THANH_CONG,
                    "Đã thêm cửa hàng: " + daLuu.getTenCuaHang());
            return REDIRECT_DANH_SACH;
        } catch (IllegalArgumentException e) {
            // Lỗi nghiệp vụ: thiếu trường bắt buộc hoặc trùng mã -> ở lại form, giữ dữ liệu đã nhập
            model.addAttribute(THONG_BAO_LOI, e.getMessage());
            return "store/them";
        } catch (DataIntegrityViolationException e) {
            // Vi phạm ràng buộc cơ sở dữ liệu (ví dụ trùng mã do hai yêu cầu cùng lúc)
            model.addAttribute(THONG_BAO_LOI, "Không thể lưu: dữ liệu vi phạm ràng buộc (mã cửa hàng có thể đã tồn tại)");
            return "store/them";
        }
    }

    // ===================== Cập nhật =====================

    /** GET /cua-hang/{id}/cap-nhat : hiển thị form cập nhật với dữ liệu hiện có. */
    @GetMapping("/{id}/cap-nhat")
    public String hienThiFormCapNhat(@PathVariable Long id,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("cuaHang", cuaHangService.timTheoId(id));
            return "store/cap-nhat";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute(THONG_BAO_LOI, e.getMessage());
            return REDIRECT_DANH_SACH;
        }
    }

    /** POST /cua-hang/{id}/cap-nhat : xử lý cập nhật cửa hàng. */
    @PostMapping("/{id}/cap-nhat")
    public String xuLyCapNhat(@PathVariable Long id,
                              @ModelAttribute("cuaHang") CuaHang cuaHang,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        // Giữ ID trên đối tượng để view dựng lại đúng đường dẫn khi phải hiển thị lại form
        cuaHang.setMaCuaHang(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute(THONG_BAO_LOI, "Dữ liệu nhập không hợp lệ, vui lòng kiểm tra lại");
            return "store/cap-nhat";
        }

        try {
            CuaHang daLuu = cuaHangService.capNhat(id, cuaHang);
            redirectAttributes.addFlashAttribute(THONG_BAO_THANH_CONG,
                    "Đã cập nhật cửa hàng: " + daLuu.getTenCuaHang());
            return REDIRECT_DANH_SACH;
        } catch (EntityNotFoundException e) {
            // Cửa hàng đã bị xóa hoặc ID không tồn tại
            redirectAttributes.addFlashAttribute(THONG_BAO_LOI, e.getMessage());
            return REDIRECT_DANH_SACH;
        } catch (IllegalArgumentException e) {
            // Lỗi nghiệp vụ: thiếu trường bắt buộc hoặc mã trùng bản ghi khác -> ở lại form
            model.addAttribute(THONG_BAO_LOI, e.getMessage());
            return "store/cap-nhat";
        } catch (DataIntegrityViolationException e) {
            model.addAttribute(THONG_BAO_LOI, "Không thể lưu: dữ liệu vi phạm ràng buộc (mã cửa hàng có thể đã tồn tại)");
            return "store/cap-nhat";
        }
    }

    // ===================== Xóa =====================

    /** POST /cua-hang/{id}/xoa : xóa cửa hàng (dùng POST để tránh xóa bằng liên kết GET). */
    @PostMapping("/{id}/xoa")
    public String xoa(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            cuaHangService.xoa(id);
            redirectAttributes.addFlashAttribute(THONG_BAO_THANH_CONG, "Đã xóa cửa hàng có mã: " + id);
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute(THONG_BAO_LOI, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            // Cửa hàng đang được dữ liệu khác tham chiếu (ví dụ là cửa hàng cha)
            redirectAttributes.addFlashAttribute(THONG_BAO_LOI,
                    "Không thể xóa: cửa hàng đang được dữ liệu khác tham chiếu");
        }
        return REDIRECT_DANH_SACH;
    }
}