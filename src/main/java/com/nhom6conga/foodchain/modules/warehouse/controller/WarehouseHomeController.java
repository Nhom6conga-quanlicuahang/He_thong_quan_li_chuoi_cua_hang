
package com.nhom6conga.foodchain.modules.warehouse.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/warehouse")
public class WarehouseHomeController {

    @GetMapping
    public String index() {
        return "warehouse/index";
    }
}
