package com.nhom6conga.foodchain.modules.admin.controller;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.ui.ExtendedModelMap;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HomeControllerTest {

    private final HomeController homeController = new HomeController();

    @Test
    void homeRedirectsEachOfNineStandardRolesToItsDashboard() {
        Map<String, String> roleRedirects = Map.of(
                "SUPER_ADMIN", "redirect:/admin",
                "DIRECTOR", "redirect:/director/reports/revenue",
                "CHAIN_MANAGER", "redirect:/chain/inventory",
                "STORE_MANAGER", "redirect:/store",
                "WAREHOUSE_MANAGER", "redirect:/warehouse",
                "WAREHOUSE_STAFF", "redirect:/warehouse-staff",
                "CASHIER", "redirect:/cashier",
                "ACCOUNTANT", "redirect:/accounting",
                "CUSTOMER", "redirect:/customer"
        );

        for (var entry : roleRedirects.entrySet()) {
            var authentication = new UsernamePasswordAuthenticationToken(
                    "user_" + entry.getKey().toLowerCase(),
                    "password",
                    List.of(new SimpleGrantedAuthority("ROLE_" + entry.getKey())));

            String view = homeController.home(authentication, new ExtendedModelMap());

            assertEquals(entry.getValue(), view);
        }
    }

    @Test
    void homeKeepsUnknownRoleOnGenericHomePage() {
        var authentication = new UsernamePasswordAuthenticationToken(
                "guest",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOM")));
        var model = new ExtendedModelMap();

        String view = homeController.home(authentication, model);

        assertEquals("home", view);
        assertEquals("guest", model.get("username"));
    }
}
