
package com.nhom6conga.foodchain.modules.chain.controller;

import com.nhom6conga.foodchain.modules.chain.service.ChainRevenueService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/chain")
public class ChainRevenueController {

    private final ChainRevenueService revenueService;

    public ChainRevenueController(
            ChainRevenueService revenueService) {
        this.revenueService = revenueService;
    }

    // Trang thống kê doanh thu
    @GetMapping("/revenue")
    public String showRevenue(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tuNgay,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate denNgay,

            Principal principal,
            Model model) {

        // 1. Mặc định: từ đầu tháng đến hôm nay
        LocalDate homNay = LocalDate.now();

        if (tuNgay == null) {
            tuNgay = homNay.withDayOfMonth(1);
        }

        if (denNgay == null) {
            denNgay = homNay;
        }

        // 2. Đưa ngày lọc lên giao diện
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);

        model.addAttribute("currentPage", "revenue");
        model.addAttribute("pageTitle", "Theo dõi doanh thu");

        // 3. Kiểm tra khoảng thời gian
        if (denNgay.isBefore(tuNgay)) {
            model.addAttribute(
                    "errorMessage",
                    "Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu."
            );

            model.addAttribute("revenueList", List.of());
            model.addAttribute("tongDoanhThu", BigDecimal.ZERO);
            model.addAttribute("tongHoaDon", 0L);
            model.addAttribute("trungBinhHoaDon", BigDecimal.ZERO);

            return "chain/revenue";
        }

        // 4. Lấy username của tài khoản đang đăng nhập
        String username = principal.getName();

        // 5. Chuyển ngày thành khoảng thời gian truy vấn
        LocalDateTime fromDate = tuNgay.atStartOfDay();
        LocalDateTime toDate = denNgay.plusDays(1).atStartOfDay();

        try {
            // 6. Lấy doanh thu theo quyền và phạm vi tài khoản
            List<Map<String, Object>> revenueList =
                    revenueService.getRevenue(
                            username,
                            fromDate,
                            toDate
                    );

            // 7. Tính tổng doanh thu và số hóa đơn
            BigDecimal tongDoanhThu = BigDecimal.ZERO;
            long tongHoaDon = 0;

            for (Map<String, Object> item : revenueList) {

                BigDecimal doanhThu =
                        (BigDecimal) item.get("tongDoanhThu");

                Number soHoaDon =
                        (Number) item.get("soHoaDon");

                if (doanhThu != null) {
                    tongDoanhThu =
                            tongDoanhThu.add(doanhThu);
                }

                if (soHoaDon != null) {
                    tongHoaDon += soHoaDon.longValue();
                }
            }

            // 8. Tính giá trị hóa đơn trung bình
            BigDecimal trungBinhHoaDon = tongHoaDon > 0
                    ? tongDoanhThu.divide(
                            BigDecimal.valueOf(tongHoaDon),
                            2,
                            RoundingMode.HALF_UP
                    )
                    : BigDecimal.ZERO;

            // 9. Gửi dữ liệu sang Thymeleaf
            model.addAttribute("revenueList", revenueList);
            model.addAttribute("tongDoanhThu", tongDoanhThu);
            model.addAttribute("tongHoaDon", tongHoaDon);
            model.addAttribute(
                    "trungBinhHoaDon",
                    trungBinhHoaDon
            );

        } catch (org.springframework.security.access.AccessDeniedException e) {

            model.addAttribute(
                    "errorMessage",
                    e.getMessage()
            );

            model.addAttribute("revenueList", List.of());
            model.addAttribute("tongDoanhThu", BigDecimal.ZERO);
            model.addAttribute("tongHoaDon", 0L);
            model.addAttribute("trungBinhHoaDon", BigDecimal.ZERO);
            model.addAttribute("currentPage", "revenue");
            model.addAttribute("pageTitle", "Tổng quan doanh thu");
        }

        return "chain/revenue";
    }
}
