package com.nhom6conga.foodchain.modules.chain.controller;

import com.nhom6conga.foodchain.modules.chain.service.ChainPurchaseRequestService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/chain/purchase-requests")
public class ChainPurchaseRequestController {

    private final ChainPurchaseRequestService service;

    public ChainPurchaseRequestController(ChainPurchaseRequestService service) {
        this.service = service;
    }

    @GetMapping
    public String index(
            @RequestParam(required = false, defaultValue = "") String tuKhoa,
            @RequestParam(required = false, defaultValue = "") String trangThai,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
            @RequestParam(required = false) Long chiTietId,
            Principal principal, Model model) {

        LocalDate today = LocalDate.now();
        if (tuNgay == null) tuNgay = today.withDayOfMonth(1);
        if (denNgay == null) denNgay = today;

        model.addAttribute("currentPage", "purchase-requests");
        model.addAttribute("pageTitle", "Đề nghị nhập hàng");
        model.addAttribute("tuKhoa", tuKhoa);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("successMessage", model.getAttribute("successMessage"));
        model.addAttribute("errorMessage", model.getAttribute("errorMessage"));
        model.addAttribute("createdRequestCode", model.getAttribute("createdRequestCode"));

        try {
            String username = principal.getName();
            List<Map<String, Object>> rows = service.findRequests(
                    username, tuKhoa, trangThai, tuNgay, denNgay);
            model.addAttribute("purchaseRequestList", rows);
            model.addAttribute("tongDeNghi", rows.size());
            model.addAttribute("choDuyet", count(rows, "CHO_DUYET"));
            model.addAttribute("daDuyet", count(rows, "DA_DUYET"));
            model.addAttribute("tuChoi", count(rows, "TU_CHOI"));
            model.addAttribute("daTaoDon", count(rows, "DA_TAO_DON"));
            model.addAttribute("warehouseList", service.findWarehouses(username));
            model.addAttribute("productList", service.findProducts(username));

            if (chiTietId != null) {
                model.addAttribute("purchaseRequestDetail",
                        service.findRequestDetail(username, chiTietId));
            }
        } catch (AccessDeniedException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            setEmpty(model);
        } catch (Exception ex) {
            model.addAttribute("errorMessage", "Không thể tải dữ liệu đề nghị nhập hàng: " + ex.getMessage());
            setEmpty(model);
        }
        return "chain/purchase-requests";
    }

    @PostMapping("/create")
    public String create(
            @RequestParam Long maKho,
            @RequestParam("maSanPham") List<Long> maSanPham,
            @RequestParam("soLuong") List<BigDecimal> soLuong,
            @RequestParam(value = "ghiChuSanPham", required = false) List<String> ghiChuSanPham,
            @RequestParam String lyDo,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            String code = service.createRequest(principal.getName(), maKho,
                    maSanPham, soLuong, ghiChuSanPham, lyDo);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Tạo đề nghị nhập hàng thành công. Phiếu " + code + " đang chờ quản lý chuỗi xem xét. Nếu cần mua bổ sung, kế toán sẽ kiểm tra ngân sách và chứng từ trước khi duyệt mua.");
            redirectAttributes.addFlashAttribute("createdRequestCode", code);
        } catch (AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/chain/purchase-requests";
    }

    private long count(List<Map<String, Object>> rows, String status) {
        return rows.stream().filter(row -> status.equals(String.valueOf(row.get("trangThai")))).count();
    }

    private void setEmpty(Model model) {
        model.addAttribute("purchaseRequestList", List.of());
        model.addAttribute("tongDeNghi", 0);
        model.addAttribute("choDuyet", 0);
        model.addAttribute("daDuyet", 0);
        model.addAttribute("tuChoi", 0);
        model.addAttribute("daTaoDon", 0);
        model.addAttribute("warehouseList", List.of());
        model.addAttribute("productList", List.of());
    }
}
