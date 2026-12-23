package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.common.constant.VaiTroConstant;
import com.nhom6conga.foodchain.common.util.SecurityUtils;
import com.nhom6conga.foodchain.modules.admin.service.AdminDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class HomeController {

    private final AdminDashboardService adminDashboardService;

    public HomeController() {
        this.adminDashboardService = null;
    }

    @Autowired
    public HomeController(AdminDashboardService adminDashboardService) {
        this.adminDashboardService = adminDashboardService;
    }

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.SUPER_ADMIN)) {
            return "redirect:/admin";
        }
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.DIRECTOR)) {
            return "redirect:/director/monitoring";
        }
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.CHAIN_MANAGER)) {
            return "redirect:/chain";
        }
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.STORE_MANAGER)) {
            return "redirect:/store";
        }
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.WAREHOUSE_MANAGER)) {
            return "redirect:/warehouse";
        }
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.WAREHOUSE_STAFF)) {
            return "redirect:/warehouse-staff";
        }
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.CASHIER)) {
            return "redirect:/cashier";
        }
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.ACCOUNTANT)) {
            return "redirect:/accounting";
        }
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.CUSTOMER)) {
            return "redirect:/customer";
        }
        model.addAttribute("username", authentication.getName());
        model.addAttribute("roleLabel", resolveRole(authentication));
        model.addAttribute("quickLinks", quickLinks(authentication));
        return "home";
    }

    private String resolveRole(Authentication authentication) {
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.CASHIER)) return "Thu ngân";
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.CUSTOMER)) return "Khách hàng thành viên";
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.WAREHOUSE_MANAGER)) return "Quản lý kho";
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.WAREHOUSE_STAFF)) return "Nhân viên kho";
        return "Nhân viên FoodChain";
    }

    private List<QuickLink> quickLinks(Authentication authentication) {
        List<QuickLink> links = new ArrayList<>();
        addLink(links, authentication, VaiTroConstant.WAREHOUSE_MANAGER, "Tổng quan kho", "Theo dõi nhập xuất, tồn kho và lô hàng.", "/warehouse", "bi-box-seam");
        addLink(links, authentication, VaiTroConstant.WAREHOUSE_STAFF, "Tác vụ kho", "Tiếp nhận hàng, kiểm kê và xử lý phiếu.", "/warehouse-staff", "bi-upc-scan");
        addLink(links, authentication, VaiTroConstant.CASHIER, "Bán hàng tại quầy", "Tạo hóa đơn và xử lý thanh toán.", "/cashier", "bi-receipt");
        addLink(links, authentication, VaiTroConstant.CUSTOMER, "Tài khoản khách hàng", "Tra cứu quyền lợi và thông tin thành viên.", "/customer", "bi-person-heart");
        addLink(links, authentication, VaiTroConstant.ACCOUNTANT, "Nghiệp vụ kế toán", "Quản lý phiếu thu chi và công nợ.", "/accounting/phieu-thu", "bi-calculator");
        return links;
    }

    private void addLink(List<QuickLink> links, Authentication authentication, String role, String title, String description, String href, String icon) {
        if (SecurityUtils.coVaiTro(authentication, role)) {
            links.add(new QuickLink(title, description, href, icon));
        }
    }

    public record QuickLink(String title, String description, String href, String icon) {}
    @GetMapping("/admin")
    public String admin(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        if (adminDashboardService != null) {
            model.addAllAttributes(adminDashboardService.loadDashboardSummary());
        }
        return "admin";
    }

    @RequestMapping("/403")
    public String accessDenied(Authentication authentication, Model model) {
        model.addAttribute("username", authentication != null ? authentication.getName() : null);
        return "error/403";
    }
}
