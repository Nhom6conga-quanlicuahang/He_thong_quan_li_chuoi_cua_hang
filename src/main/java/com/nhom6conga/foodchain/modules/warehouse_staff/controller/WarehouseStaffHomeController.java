
package com.nhom6conga.foodchain.modules.warehouse_staff.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/warehouse-staff")
public class WarehouseStaffHomeController {

    @GetMapping
    public String index() {
        return "warehouse_staff/index";
    }
}
