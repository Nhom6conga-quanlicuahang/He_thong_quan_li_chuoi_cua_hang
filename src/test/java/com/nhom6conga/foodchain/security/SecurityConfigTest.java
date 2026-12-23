package com.nhom6conga.foodchain.security;

import com.nhom6conga.foodchain.common.constant.VaiTroConstant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = {
        SecurityConfigTest.TestEndpointsController.class,
        AuthPageController.class
})
@Import({SecurityConfig.class, SecurityConfigTest.TestEndpointsController.class, AuthPageController.class})
class SecurityConfigTest {

    private static final Map<String, String> ROLE_TO_URL = Map.of(
            VaiTroConstant.SUPER_ADMIN, "/admin/test",
            VaiTroConstant.DIRECTOR, "/director/test",
            VaiTroConstant.CHAIN_MANAGER, "/chain/test",
            VaiTroConstant.STORE_MANAGER, "/store/test",
            VaiTroConstant.WAREHOUSE_MANAGER, "/warehouse/test",
            VaiTroConstant.WAREHOUSE_STAFF, "/warehouse-staff/test",
            VaiTroConstant.CASHIER, "/cashier/test",
            VaiTroConstant.CUSTOMER, "/customer/test",
            VaiTroConstant.ACCOUNTANT, "/accounting/test"
    );

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unauthenticatedUserIsRedirectedToLoginForAllModules() throws Exception {
        for (String url : ROLE_TO_URL.values()) {
            mockMvc.perform(get(url))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }
    }

    @Test
    void loginPageIsPublicAndShowsForgotPasswordContactDialog() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(content().string(containsString("Quên mật khẩu?")))
                .andExpect(content().string(containsString("admin.foodchain@gmail.com")))
                .andExpect(content().string(containsString(
                        "Để đặt lại mật khẩu, vui lòng liên hệ quản trị viên hệ thống.")));
    }

    @Test
    void eachOfNineStandardRolesCanAccessOnlyItsOwnModule() throws Exception {
        for (var entry : ROLE_TO_URL.entrySet()) {
            String role = entry.getKey();
            String allowedUrl = entry.getValue();

            mockMvc.perform(get(allowedUrl).with(authenticatedAs(role)))
                    .andExpect(status().isOk());

            for (var otherEntry : ROLE_TO_URL.entrySet()) {
                String otherRole = otherEntry.getKey();
                if (!otherRole.equals(role)) {
                    boolean directorAccessingAccounting =
                            VaiTroConstant.DIRECTOR.equals(role)
                                    && VaiTroConstant.ACCOUNTANT.equals(otherRole);
                    if (directorAccessingAccounting) {
                        mockMvc.perform(get(otherEntry.getValue()).with(authenticatedAs(role)))
                                .andExpect(status().isOk());
                    } else {
                        mockMvc.perform(get(otherEntry.getValue()).with(authenticatedAs(role)))
                                .andExpect(status().isForbidden())
                                .andExpect(forwardedUrl("/403"));
                    }

                }
            }
        }

        // Chain manager và mọi vai trò đều bị chặn khỏi /chain/revenue (doanh thu chỉ thuộc Kế toán -> Giám đốc)
        for (String role : ROLE_TO_URL.keySet()) {
            mockMvc.perform(get("/chain/revenue/test").with(authenticatedAs(role)))
                    .andExpect(status().isForbidden())
                    .andExpect(forwardedUrl("/403"));
        }
    }

    @Test
    void onlyChainManagersCanAccessPromotionManagement() throws Exception {
        for (String role : ROLE_TO_URL.keySet()) {
            if (VaiTroConstant.CHAIN_MANAGER.equals(role)) {
                mockMvc.perform(get("/chain/promotions/test").with(authenticatedAs(role)))
                        .andExpect(status().isOk());
            } else {
                mockMvc.perform(get("/chain/promotions/test").with(authenticatedAs(role)))
                        .andExpect(status().isForbidden())
                        .andExpect(forwardedUrl("/403"));
            }
        }
    }

    @Test
    void directorCanViewAccountingButCannotOpenFormsOrChangeRecords() throws Exception {
        mockMvc.perform(get("/accounting/test").with(authenticatedAs(VaiTroConstant.DIRECTOR)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/accounting/phieu-thu/them")
                        .with(authenticatedAs(VaiTroConstant.DIRECTOR)))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/403"));
        mockMvc.perform(get("/accounting/phieu-thu/1/sua")
                        .with(authenticatedAs(VaiTroConstant.DIRECTOR)))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/403"));
        mockMvc.perform(get("/accounting/phieu-thu/them")
                        .with(authenticatedAs(VaiTroConstant.ACCOUNTANT)))
                .andExpect(status().isOk());
    }

    private RequestPostProcessor authenticatedAs(String role) {
        return request -> {
            var auth = new UsernamePasswordAuthenticationToken(
                    "user_" + role.toLowerCase(),
                    "password",
                    List.of(new SimpleGrantedAuthority("ROLE_" + role)));
            var session = new MockHttpSession();
            session.setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    new SecurityContextImpl(auth));
            request.setSession(session);
            return request;
        };
    }

    @RestController
    static class TestEndpointsController {
        @GetMapping({
                "/admin/test",
                "/director/test",
                "/chain/test",
                "/chain/promotions/test",
                "/chain/revenue/test",
                "/store/test",
                "/warehouse/test",
                "/warehouse-staff/test",
                "/cashier/test",
                "/customer/test",
                "/accounting/test",
                "/accounting/phieu-thu",
                "/accounting/phieu-thu/them",
                "/accounting/phieu-thu/{id}/sua"
        })
        String ok() {
            return "ok";
        }

    }
}
