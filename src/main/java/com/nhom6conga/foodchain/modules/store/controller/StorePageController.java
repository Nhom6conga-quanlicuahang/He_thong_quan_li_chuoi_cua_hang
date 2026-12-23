package com.nhom6conga.foodchain.modules.store.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/store")
public class StorePageController {

    @GetMapping
    public String home(Authentication authentication, Model model) {
        return page(authentication, model, "store/index", "Tổng quan cửa hàng", "store-home");
    }

    @GetMapping("/employees/page")
    public String employees(Authentication authentication, Model model) {
        return page(authentication, model, "store/employees", "Nhân viên cửa hàng", "store-employees");
    }

    @GetMapping("/shifts/page")
    public String shifts(Authentication authentication, Model model) {
        return page(authentication, model, "store/shifts", "Ca làm việc", "store-shifts");
    }

    @GetMapping("/my-shifts/page")
    public String myShifts(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("pageTitle", "Ca của tôi");
        model.addAttribute("pageSub", "Tự xác nhận giờ vào và giờ ra");
        model.addAttribute("activeMenu", "my-shifts");
        return "store/my-shifts";
    }

    @GetMapping("/inventory/page")
    public String inventory(Authentication authentication, Model model) {
        return page(authentication, model, "store/inventory", "Tồn kho cửa hàng", "store-inventory");
    }

    @GetMapping("/products/page")
    public String products(Authentication authentication, Model model) {
        return page(authentication, model, "store/products", "Phân tích sản phẩm", "store-products");
    }

    @GetMapping("/proposals/page")
    public String proposals(Authentication authentication, Model model) {
        return page(authentication, model, "store/proposals", "Đề xuất vận hành", "store-proposals");
    }

    @GetMapping("/equipment-reports/page")
    public String equipment(Authentication authentication, Model model) {
        return page(authentication, model, "store/equipment", "Báo hỏng thiết bị", "store-equipment");
    }

    private String page(Authentication authentication, Model model, String view, String title, String activeMenu) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("pageTitle", title);
        model.addAttribute("pageSub", "Phân hệ quản lý cửa hàng");
        model.addAttribute("activeMenu", activeMenu);
        return view;
    }
}
