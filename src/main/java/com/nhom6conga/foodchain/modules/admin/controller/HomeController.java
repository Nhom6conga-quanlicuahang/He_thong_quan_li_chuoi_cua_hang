package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.common.constant.VaiTroConstant;
import com.nhom6conga.foodchain.common.util.SecurityUtils;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.SUPER_ADMIN)) {
            return "redirect:/admin";
        }
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.DIRECTOR)) {
            return "redirect:/director/reports/revenue";
        }
        if (SecurityUtils.coVaiTro(authentication, VaiTroConstant.CHAIN_MANAGER)) {
            return "redirect:/chain/revenue";
        }
        model.addAttribute("username", authentication.getName());
        return "home";
    }
    @GetMapping("/admin")
    public String admin(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        return "admin";
    }

    @RequestMapping("/403")
    public String accessDenied(Authentication authentication, Model model) {
        model.addAttribute("username", authentication != null ? authentication.getName() : null);
        return "error/403";
    }
}
