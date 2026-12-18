package com.nhom6conga.foodchain.modules.chain.controller;

import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderDTO;
import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderFilterOptionDTO;
import com.nhom6conga.foodchain.modules.chain.service.ChainOrderService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/chain")
public class ChainOrderController {

    private final ChainOrderService orderService;

    public ChainOrderController(ChainOrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public String showOrders(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
            @RequestParam(required = false) String trangThai,
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) Long khuVuc,
            @RequestParam(required = false) Long cuaHang,
            @RequestParam(required = false) Long nhanVien,
            Principal principal,
            Model model) {

        LocalDate homNay = LocalDate.now();
        if (tuNgay == null) tuNgay = YearMonth.now().atDay(1);
        if (denNgay == null) denNgay = homNay;

        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("tuKhoa", tuKhoa);
        model.addAttribute("khuVuc", khuVuc);
        model.addAttribute("cuaHang", cuaHang);
        model.addAttribute("nhanVien", nhanVien);
        model.addAttribute("currentPage", "orders");
        model.addAttribute("pageTitle", "Theo dõi đơn hàng");

        try {
            Map<String, List<ChainOrderFilterOptionDTO>> filterOptions =
                    orderService.getFilterOptions(principal.getName());
            model.addAllAttributes(filterOptions);
        } catch (AccessDeniedException e) {
            model.addAttribute("khuVucList", List.of());
            model.addAttribute("cuaHangList", List.of());
            model.addAttribute("nhanVienList", List.of());
            model.addAttribute("errorMessage", e.getMessage());
            setEmptyData(model);
            return "chain/orders";
        } catch (Exception e) {
            model.addAttribute("khuVucList", List.of());
            model.addAttribute("cuaHangList", List.of());
            model.addAttribute("nhanVienList", List.of());
            model.addAttribute("errorMessage", "Không thể tải danh sách bộ lọc đơn hàng.");
            setEmptyData(model);
            return "chain/orders";
        }

        if (tuNgay.isAfter(denNgay)) {
            model.addAttribute("errorMessage", "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc.");
            setEmptyData(model);
            return "chain/orders";
        }

        try {
            List<ChainOrderDTO> orderList = orderService.getOrders(
                    principal.getName(), tuNgay, denNgay, trangThai,
                    tuKhoa, khuVuc, cuaHang, nhanVien
            );

            long choThanhToan = 0, daThanhToan = 0, daHuy = 0, hoanMotPhan = 0, daHoan = 0;
            BigDecimal tongGiaTri = BigDecimal.ZERO;
            BigDecimal tongTienDaHoan = BigDecimal.ZERO;

            for (ChainOrderDTO item : orderList) {
                if (item.getTongThanhToan() != null) tongGiaTri = tongGiaTri.add(item.getTongThanhToan());
                if (item.getTienDaHoan() != null) tongTienDaHoan = tongTienDaHoan.add(item.getTienDaHoan());
                if (item.getTrangThai() == null) continue;
                switch (item.getTrangThai()) {
                    case "CHO_THANH_TOAN" -> choThanhToan++;
                    case "DA_THANH_TOAN" -> daThanhToan++;
                    case "DA_HUY" -> daHuy++;
                    case "HOAN_MOT_PHAN" -> hoanMotPhan++;
                    case "DA_HOAN" -> daHoan++;
                    default -> { }
                }
            }

            model.addAttribute("orderList", orderList);
            model.addAttribute("tongDonHang", orderList.size());
            model.addAttribute("choThanhToan", choThanhToan);
            model.addAttribute("daThanhToan", daThanhToan);
            model.addAttribute("daHuy", daHuy);
            model.addAttribute("hoanMotPhan", hoanMotPhan);
            model.addAttribute("daHoan", daHoan);
            model.addAttribute("tongGiaTri", tongGiaTri);
            model.addAttribute("tongTienDaHoan", tongTienDaHoan);
        } catch (AccessDeniedException e) {
            model.addAttribute("khuVucList", List.of());
            model.addAttribute("cuaHangList", List.of());
            model.addAttribute("nhanVienList", List.of());
            model.addAttribute("errorMessage", e.getMessage());
            setEmptyData(model);
        } catch (Exception e) {
            model.addAttribute("khuVucList", List.of());
            model.addAttribute("cuaHangList", List.of());
            model.addAttribute("nhanVienList", List.of());
            model.addAttribute("errorMessage", "Không thể tải dữ liệu đơn hàng. Vui lòng kiểm tra cấu hình và thử lại.");
            setEmptyData(model);
        }
        return "chain/orders";
    }

    /** API trả dữ liệu cho modal chi tiết ngay trong orders.html. */
    @GetMapping("/orders/{id}/detail")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getOrderDetail(@PathVariable Long id, Principal principal) {
        try {
            return ResponseEntity.ok(orderService.getOrderDetail(principal.getName(), id));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error("Không thể tải chi tiết hóa đơn. Vui lòng thử lại."));
        }
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", message);
        return body;
    }

    private void setEmptyData(Model model) {
        model.addAttribute("orderList", List.of());
        model.addAttribute("tongDonHang", 0L);
        model.addAttribute("choThanhToan", 0L);
        model.addAttribute("daThanhToan", 0L);
        model.addAttribute("daHuy", 0L);
        model.addAttribute("hoanMotPhan", 0L);
        model.addAttribute("daHoan", 0L);
        model.addAttribute("tongGiaTri", BigDecimal.ZERO);
        model.addAttribute("tongTienDaHoan", BigDecimal.ZERO);
    }
}
