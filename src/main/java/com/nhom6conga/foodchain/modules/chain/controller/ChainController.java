package com.nhom6conga.foodchain.modules.chain.controller;

import com.nhom6conga.foodchain.modules.chain.service.ChainService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/chain")
public class ChainController {

    private final ChainService chainService;

    public ChainController(ChainService chainService) {
        this.chainService = chainService;
    }

    @GetMapping({"", "/dashboard"})
    public String dashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Model model) {
        LocalDate today = LocalDate.now();
        from = from == null ? today.withDayOfMonth(1) : from;
        to = to == null ? today : to;
        if (from.isAfter(to)) {
            model.addAttribute("errorMessage", "Ngày bắt đầu không được lớn hơn ngày kết thúc.");
            from = today.withDayOfMonth(1);
            to = today;
        }
        model.addAttribute("summary", chainService.getDashboardSummary(Date.valueOf(from), Date.valueOf(to.plusDays(1))));
        addCommon(model, "dashboard", "Dashboard – Tổng quan toàn chuỗi", from, to, "");
        return "chain/dashboard";
    }

    @GetMapping({"/revenue", "/profit", "/orders", "/inventory", "/transfers", "/prices", "/promotions", "/purchase-requests", "/operations"})
    public String page(
            jakarta.servlet.http.HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false, defaultValue = "") String keyword,
            Model model) {
        String page = request.getRequestURI().substring("/chain/".length());
        LocalDate today = LocalDate.now();
        from = from == null ? today.withDayOfMonth(1) : from;
        to = to == null ? today : to;
        if (from.isAfter(to)) {
            model.addAttribute("errorMessage", "Ngày bắt đầu không được lớn hơn ngày kết thúc.");
            from = today.withDayOfMonth(1);
            to = today;
        }

        String title = titleFor(page);
        try {
            List<Map<String, Object>> rows = chainService.getRows(
                    page, Date.valueOf(from), Date.valueOf(to.plusDays(1)), keyword);
            model.addAttribute("rows", rows);
        } catch (BadSqlGrammarException ex) {
            model.addAttribute("rows", List.of());
            model.addAttribute("errorMessage", "Không thể tải dữ liệu do câu truy vấn chưa tương thích với cấu trúc Database hiện tại. Vui lòng kiểm tra schema.sql.");
        }

        addCommon(model, page, title, from, to, keyword);
        if ("profit".equals(page)) {
            model.addAttribute("profitNotice", "Lợi nhuận là số tạm tính theo giá nhập bình quân từ các phiếu nhập đã xác nhận. Cửa hàng có dòng bán thiếu giá vốn sẽ không hiển thị lợi nhuận tạm tính.");
        }
        return "chain/list";
    }

    private void addCommon(Model model, String page, String title, LocalDate from, LocalDate to, String keyword) {
        model.addAttribute("currentPage", page);
        model.addAttribute("pageTitle", title);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("keyword", keyword);
    }

    private String titleFor(String page) {
        return switch (page) {
            case "revenue" -> "Revenue Overview – Doanh thu";
            case "profit" -> "Profit Overview – Lợi nhuận";
            case "orders" -> "Order Monitoring – Theo dõi hóa đơn";
            case "inventory" -> "Inventory Overview – Tồn kho";
            case "transfers" -> "Stock Transfer – Điều phối hàng hóa";
            case "prices" -> "Price Management – Giá bán và duyệt giá";
            case "promotions" -> "Promotion Management – Khuyến mãi";
            case "purchase-requests" -> "Purchase Requests – Đề nghị nhập hàng";
            case "operations" -> "Operation Monitoring – Giám sát vận hành";
            default -> "Quản lý chuỗi";
        };
    }
}
