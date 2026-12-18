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
