package com.nhom6conga.foodchain.modules.admin.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        return "home";
        
    }
    @GetMapping("/admin")
public String admin(Authentication authentication, Model model) {
    model.addAttribute("username", authentication.getName());
    return "admin";
}
}