package com.nhom6conga.foodchain.modules.cashier.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cashier")
public class CashierHomeController {

    @GetMapping
    public String home(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        return "cashier/index";
    }

    @GetMapping("/timekeeping")
    public String timekeeping(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        return "cashier/timekeeping";
    }

    @GetMapping("/customers/register")
    public String customerRegistration(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("activeMenu", "cashier-customer-register");
        return "cashier/customer-registration";
    }
}
