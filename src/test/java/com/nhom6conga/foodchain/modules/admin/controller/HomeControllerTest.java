package com.nhom6conga.foodchain.modules.admin.controller;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.ui.ExtendedModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HomeControllerTest {

    private final HomeController homeController = new HomeController();

    @Test
    void homeRedirectsSystemAdministratorToDashboard() {
        var authentication = new UsernamePasswordAuthenticationToken(
                "admin",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN")));

        String view = homeController.home(authentication, new ExtendedModelMap());

        assertEquals("redirect:/admin", view);
    }

    @Test
    void homeKeepsOtherRolesOnGenericHomePage() {
        var authentication = new UsernamePasswordAuthenticationToken(
                "staff",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_CASHIER")));
        var model = new ExtendedModelMap();

        String view = homeController.home(authentication, model);

        assertEquals("home", view);
        assertEquals("staff", model.get("username"));
    }
}
