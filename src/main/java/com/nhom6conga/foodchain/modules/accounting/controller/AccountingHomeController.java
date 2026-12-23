package com.nhom6conga.foodchain.modules.accounting.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/accounting")
public class AccountingHomeController {

    @GetMapping
    public String home() {
        return "accounting/index";
    }
}
