
package com.nhom6conga.foodchain.modules.chain.controller;

import com.nhom6conga.foodchain.modules.chain.dto.ChainProfitDTO;
import com.nhom6conga.foodchain.modules.chain.service.ChainProfitService;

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
public class ChainProfitController {

    private final ChainProfitService profitService;

    public ChainProfitController(ChainProfitService profitService) {
        this.profitService = profitService;
    }

    @GetMapping("/profit")
    public String showProfit(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tuNgay,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate denNgay,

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
        model.addAttribute("currentPage", "profit");
        model.addAttribute("pageTitle", "Theo dõi lợi nhuận");

        // Kiểm tra khoảng thời gian.
        if (tuNgay.isAfter(denNgay)) {
            model.addAttribute(
                    "errorMessage",
                    "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc."
            );

            model.addAttribute("profitList", List.of());
            setZeroValues(model);

            return "chain/profit";
        }

        try {

            List<ChainProfitDTO> profitList =
                    profitService.getProfitByStore(
                            principal.getName(),
                            tuNgay,
                            denNgay
                    );

            BigDecimal tongDoanhThu = BigDecimal.ZERO;
            BigDecimal tongGiaVon = BigDecimal.ZERO;
            BigDecimal tongChiPhi = BigDecimal.ZERO;

            long soDongThieuGiaVon = 0;

            for (ChainProfitDTO item : profitList) {

                if (item.getDoanhThu() != null) {
                    tongDoanhThu = tongDoanhThu.add(item.getDoanhThu());
                }

                if (item.getGiaVon() != null) {
                    tongGiaVon = tongGiaVon.add(item.getGiaVon());
                }

                if (item.getChiPhiHoatDong() != null) {
                    tongChiPhi = tongChiPhi.add(
                            item.getChiPhiHoatDong()
                    );
                }

                if (item.getSoDongThieuGiaVon() != null) {
                    soDongThieuGiaVon += item.getSoDongThieuGiaVon();
                }
            }

            // Chỉ tính lợi nhuận khi đã xác định đủ giá vốn.
            BigDecimal loiNhuanGop = null;
            BigDecimal loiNhuanTamTinh = null;

            if (soDongThieuGiaVon == 0) {
                loiNhuanGop = tongDoanhThu.subtract(tongGiaVon);
                loiNhuanTamTinh = loiNhuanGop.subtract(tongChiPhi);
            }

            model.addAttribute("profitList", profitList);
            model.addAttribute("tongDoanhThu", tongDoanhThu);
            model.addAttribute("tongGiaVon", tongGiaVon);
            model.addAttribute("tongChiPhi", tongChiPhi);
            model.addAttribute("tongLoiNhuanGop", loiNhuanGop);
            model.addAttribute("tongLoiNhuanTamTinh", loiNhuanTamTinh);
            model.addAttribute("soDongThieuGiaVon", soDongThieuGiaVon);

        } catch (AccessDeniedException e) {

            // Tài khoản không có phạm vi quản lý hợp lệ.
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("profitList", List.of());
            setZeroValues(model);

        } catch (Exception e) {

            // Lỗi khi truy vấn hoặc xử lý dữ liệu.
            model.addAttribute(
                    "errorMessage",
                    "Không thể tải dữ liệu lợi nhuận. Vui lòng thử lại."
            );

            model.addAttribute("profitList", List.of());
            setZeroValues(model);
        }

        return "chain/profit";
    }

    private void setZeroValues(Model model) {
        model.addAttribute("tongDoanhThu", BigDecimal.ZERO);
        model.addAttribute("tongGiaVon", BigDecimal.ZERO);
        model.addAttribute("tongChiPhi", BigDecimal.ZERO);
        model.addAttribute("tongLoiNhuanGop", null);
        model.addAttribute("tongLoiNhuanTamTinh", null);
        model.addAttribute("soDongThieuGiaVon", 0L);
    }
}
