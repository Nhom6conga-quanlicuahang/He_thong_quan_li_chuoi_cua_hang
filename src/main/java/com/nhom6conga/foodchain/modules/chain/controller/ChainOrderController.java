
package com.nhom6conga.foodchain.modules.chain.controller;

import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderDTO;
import com.nhom6conga.foodchain.modules.chain.service.ChainOrderService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Controller
@RequestMapping("/chain")
public class ChainOrderController {

    private final ChainOrderService orderService;

    public ChainOrderController(ChainOrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public String showOrders(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tuNgay,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate denNgay,

            @RequestParam(required = false)
            String trangThai,

            Principal principal,
            Model model) {

        LocalDate homNay = LocalDate.now();

        if (tuNgay == null) {
            tuNgay = YearMonth.now().atDay(1);
        }

        if (denNgay == null) {
            denNgay = homNay;
        }

        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("currentPage", "orders");
        model.addAttribute("pageTitle", "Theo dõi đơn hàng");

        if (tuNgay.isAfter(denNgay)) {
            model.addAttribute(
                    "errorMessage",
                    "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc."
            );

            setEmptyData(model);
            return "chain/orders";
        }

        try {

            List<ChainOrderDTO> orderList =
                    orderService.getOrders(
                            principal.getName(),
                            tuNgay,
                            denNgay,
                            trangThai
                    );

            long tongDonHang = orderList.size();
            long choThanhToan = 0;
            long daThanhToan = 0;
            long daHuy = 0;
            long hoanMotPhan = 0;
            long daHoan = 0;

            BigDecimal tongGiaTri = BigDecimal.ZERO;
            BigDecimal tongTienDaHoan = BigDecimal.ZERO;

            for (ChainOrderDTO item : orderList) {

                if (item.getTongThanhToan() != null) {
                    tongGiaTri = tongGiaTri.add(
                            item.getTongThanhToan()
                    );
                }

                if (item.getTienDaHoan() != null) {
                    tongTienDaHoan = tongTienDaHoan.add(
                            item.getTienDaHoan()
                    );
                }

                switch (item.getTrangThai()) {
                    case "CHO_THANH_TOAN" -> choThanhToan++;
                    case "DA_THANH_TOAN" -> daThanhToan++;
                    case "DA_HUY" -> daHuy++;
                    case "HOAN_MOT_PHAN" -> hoanMotPhan++;
                    case "DA_HOAN" -> daHoan++;
                }
            }

            model.addAttribute("orderList", orderList);
            model.addAttribute("tongDonHang", tongDonHang);
            model.addAttribute("choThanhToan", choThanhToan);
            model.addAttribute("daThanhToan", daThanhToan);
            model.addAttribute("daHuy", daHuy);
            model.addAttribute("hoanMotPhan", hoanMotPhan);
            model.addAttribute("daHoan", daHoan);
            model.addAttribute("tongGiaTri", tongGiaTri);
            model.addAttribute("tongTienDaHoan", tongTienDaHoan);

        } catch (AccessDeniedException e) {

            model.addAttribute("errorMessage", e.getMessage());
            setEmptyData(model);

        } catch (Exception e) {

            model.addAttribute(
                    "errorMessage",
                    "Không thể tải dữ liệu đơn hàng. Vui lòng thử lại."
            );

            setEmptyData(model);
        }

        return "chain/orders";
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
