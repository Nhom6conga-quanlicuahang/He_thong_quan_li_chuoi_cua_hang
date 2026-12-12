package com.nhom6conga.foodchain.modules.chain.controller;

import com.nhom6conga.foodchain.modules.chain.service.ChainManagementService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/chain")
public class ChainManagementController {
    private final ChainManagementService service;
    public ChainManagementController(ChainManagementService service) { this.service = service; }

    @GetMapping("/inventory")
    public String inventory(
            @RequestParam(required = false, defaultValue = "") String tuKhoa,
            @RequestParam(required = false, defaultValue = "") String tinhTrang,
            Principal p, Model m) {
        base(m, "inventory", "Theo dõi tồn kho");
        m.addAttribute("tuKhoa", tuKhoa);
        m.addAttribute("tinhTrang", tinhTrang);
        try {
            List<Map<String, Object>> rows = service.inventory(p.getName(), tuKhoa, tinhTrang);
            m.addAttribute("inventoryList", rows);
            m.addAttribute("tongDongTonKho", rows.size());
            m.addAttribute("soDongTonThap", countInventoryStatus(rows, "TON_THAP"));
            m.addAttribute("soDongSapHetHan", countInventoryStatus(rows, "SAP_HET_HAN"));
            m.addAttribute("soDongHetHan", countInventoryStatus(rows, "HET_HAN"));
        } catch (AccessDeniedException e) {
            m.addAttribute("errorMessage", e.getMessage());
            setEmptyInventory(m);
        } catch (Exception e) {
            m.addAttribute("errorMessage", "Không thể tải dữ liệu tồn kho: " + e.getMessage());
            setEmptyInventory(m);
        }
        return "chain/inventory";
    }

    private long countInventoryStatus(List<Map<String, Object>> rows, String status) {
        return rows.stream().filter(row -> status.equals(String.valueOf(row.get("tinhTrang")))).count();
    }

    private void setEmptyInventory(Model model) {
        model.addAttribute("inventoryList", List.of());
        model.addAttribute("tongDongTonKho", 0);
        model.addAttribute("soDongTonThap", 0);
        model.addAttribute("soDongSapHetHan", 0);
        model.addAttribute("soDongHetHan", 0);
    }
    @GetMapping("/transfers")
    public String transfers(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
            @RequestParam(required = false, defaultValue = "") String trangThai,
            @RequestParam(required = false, defaultValue = "") String tuKhoa,
            @RequestParam(required = false) Long chiTietId,
            Principal p, Model m) {
        LocalDate today = LocalDate.now();
        if (tuNgay == null) tuNgay = today.withDayOfMonth(1);
        if (denNgay == null) denNgay = today;
        base(m, "transfers", "Điều chuyển hàng hóa");
        m.addAttribute("tuNgay", tuNgay);
        m.addAttribute("denNgay", denNgay);
        m.addAttribute("trangThai", trangThai);
        m.addAttribute("tuKhoa", tuKhoa);
        if (denNgay.isBefore(tuNgay)) {
            m.addAttribute("errorMessage", "Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu.");
            setEmptyTransfers(m);
            return "chain/transfers";
        }
        try {
            List<Map<String, Object>> rows = service.transfers(p.getName(), tuNgay.atStartOfDay(),
                    denNgay.plusDays(1).atStartOfDay(), trangThai, tuKhoa);
            m.addAttribute("transferList", rows);
            m.addAttribute("tongPhieu", rows.size());
            m.addAttribute("choDuyet", countTransferStatus(rows, "CHO_DUYET"));
            m.addAttribute("dangXuLy", countTransferStatus(rows, "DA_DUYET")
                    + countTransferStatus(rows, "DANG_VAN_CHUYEN"));
            m.addAttribute("daNhan", countTransferStatus(rows, "DA_NHAN"));
            m.addAttribute("canXuLyChenhLech", countTransferStatus(rows, "CHO_XU_LY_CHENH_LECH"));

            // Khi người dùng chọn Chi tiết, nạp dữ liệu vào ngay trang danh sách.
            if (chiTietId != null) {
                Map<String, Object> detail = service.transferDetail(p.getName(), chiTietId);
                m.addAttribute("transfer", detail);
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> items = (List<Map<String, Object>>) detail.get("chiTietHang");
                m.addAttribute("transferItems", items);
            }
        } catch (org.springframework.web.server.ResponseStatusException e) {
            m.addAttribute("errorMessage", e.getReason());
            m.addAttribute("transfer", null);
            m.addAttribute("transferItems", List.of());
        } catch (AccessDeniedException e) {
            m.addAttribute("errorMessage", e.getMessage());
            setEmptyTransfers(m);
        } catch (Exception e) {
            m.addAttribute("errorMessage", "Không thể tải phiếu điều chuyển: " + e.getMessage());
            setEmptyTransfers(m);
        }
        return "chain/transfers";
    }

    private long countTransferStatus(List<Map<String, Object>> rows, String status) {
        return rows.stream().filter(row -> status.equals(String.valueOf(row.get("trangThai")))).count();
    }

    private void setEmptyTransfers(Model model) {
        model.addAttribute("transferList", List.of());
        model.addAttribute("tongPhieu", 0);
        model.addAttribute("choDuyet", 0);
        model.addAttribute("dangXuLy", 0);
        model.addAttribute("daNhan", 0);
        model.addAttribute("canXuLyChenhLech", 0);
    }
@GetMapping("/prices")
public String prices(Principal p, Model m) {
    base(m, "prices", "Quản lý giá bán");

    try {
        String username = p.getName();

        m.addAttribute("priceList", service.prices(username));
        m.addAttribute("priceProductList", service.priceProducts(username));

    } catch (AccessDeniedException e) {
        m.addAttribute("errorMessage", e.getMessage());
        m.addAttribute("priceList", List.of());
        m.addAttribute("priceProductList", List.of());

    } catch (Exception e) {
        m.addAttribute("errorMessage",
                "Không thể tải dữ liệu giá bán: " + e.getMessage());
        m.addAttribute("priceList", List.of());
        m.addAttribute("priceProductList", List.of());
    }

    return "chain/prices";
}
@PostMapping("/prices/create")
public String createPriceProposal(
        @RequestParam Long maSanPham,
        @RequestParam BigDecimal giaMoi,
        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime hieuLucTu,
        @RequestParam String lyDo,
        Principal p,
        RedirectAttributes redirectAttributes) {

    try {
        service.createPriceProposal(
                p.getName(),
                maSanPham,
                giaMoi,
                hieuLucTu,
                lyDo
        );

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Tạo đề xuất thay đổi giá thành công. Vui lòng chờ phê duyệt."
        );

    } catch (Exception e) {
        redirectAttributes.addFlashAttribute(
                "errorMessage",
                "Không thể tạo đề xuất: " + e.getMessage()
        );
    }

    return "redirect:/chain/prices";
}
@PostMapping("/prices/{id}/approve")
public String approvePriceProposal(
        @org.springframework.web.bind.annotation.PathVariable Long id,
        Principal p,
        RedirectAttributes redirectAttributes) {

    try {
        service.approvePriceProposal(p.getName(), id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Phê duyệt đề xuất thay đổi giá thành công."
        );

    } catch (Exception e) {
        redirectAttributes.addFlashAttribute(
                "errorMessage",
                "Không thể phê duyệt đề xuất: " + e.getMessage()
        );
    }

    return "redirect:/chain/prices";
}
@PostMapping("/prices/{id}/reject")
public String rejectPriceProposal(
        @org.springframework.web.bind.annotation.PathVariable Long id,
        Principal p,
        RedirectAttributes redirectAttributes) {

    try {
        service.rejectPriceProposal(p.getName(), id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã từ chối đề xuất thay đổi giá."
        );

    } catch (Exception e) {
        redirectAttributes.addFlashAttribute(
                "errorMessage",
                "Không thể từ chối đề xuất: " + e.getMessage()
        );
    }

    return "redirect:/chain/prices";
}
    @GetMapping("/promotions")
    public String promotions(Principal p, Model m) {
        return show(p,m,"promotions","Quản lý khuyến mãi","promotionList", service::promotions);
    }
    @GetMapping("/purchase-requests")
    public String purchaseRequests(Principal p, Model m) {
        return show(p,m,"purchase-requests","Đề nghị nhập hàng","purchaseRequestList", service::purchaseRequests);
    }

    @GetMapping("/operations")
    public String operations(
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate denNgay,
            Principal p, Model m) {
        LocalDate today=LocalDate.now();
        if (tuNgay==null) tuNgay=today.withDayOfMonth(1);
        if (denNgay==null) denNgay=today;
        m.addAttribute("tuNgay",tuNgay); m.addAttribute("denNgay",denNgay);
        base(m,"operations","Giám sát hoạt động");
        if (denNgay.isBefore(tuNgay)) {
            m.addAttribute("errorMessage","Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu.");
            m.addAttribute("operationList",List.of());
            return "chain/operations";
        }
        try {
            m.addAttribute("operationList",service.operations(p.getName(),tuNgay.atStartOfDay(),denNgay.plusDays(1).atStartOfDay()));
        } catch (AccessDeniedException e) {
            m.addAttribute("errorMessage",e.getMessage()); m.addAttribute("operationList",List.of());
        } catch (Exception e) {
            m.addAttribute("errorMessage","Không thể tải nhật ký hoạt động: "+e.getMessage()); m.addAttribute("operationList",List.of());
        }
        return "chain/operations";
    }

    private String show(Principal p, Model m, String page, String title, String key,
                        java.util.function.Function<String,List<Map<String,Object>>> loader) {
        base(m,page,title);
        try { m.addAttribute(key,loader.apply(p.getName())); }
        catch (AccessDeniedException e) { m.addAttribute("errorMessage",e.getMessage()); m.addAttribute(key,List.of()); }
        catch (Exception e) { m.addAttribute("errorMessage","Không thể tải dữ liệu: "+e.getMessage()); m.addAttribute(key,List.of()); }
        return "chain/"+page;
    }
    private void base(Model m,String page,String title) {
        m.addAttribute("currentPage",page); m.addAttribute("pageTitle",title);
    }
}
