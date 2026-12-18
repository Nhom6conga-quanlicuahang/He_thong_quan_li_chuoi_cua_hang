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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SecurityConfigTest.TestEndpointsController.class)
@Import({SecurityConfig.class, SecurityConfigTest.TestEndpointsController.class})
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
    void eachOfNineStandardRolesCanAccessOnlyItsOwnModule() throws Exception {
        for (var entry : ROLE_TO_URL.entrySet()) {
            String role = entry.getKey();
            String allowedUrl = entry.getValue();

            mockMvc.perform(get(allowedUrl).with(authenticatedAs(role)))
                    .andExpect(status().isOk());

            for (var otherEntry : ROLE_TO_URL.entrySet()) {
                if (!otherEntry.getKey().equals(role)) {
                    mockMvc.perform(get(otherEntry.getValue()).with(authenticatedAs(role)))
                            .andExpect(status().isForbidden())
                            .andExpect(forwardedUrl("/403"));
                }
            }
        }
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
                "/store/test",
                "/warehouse/test",
                "/warehouse-staff/test",
                "/cashier/test",
                "/customer/test",
                "/accounting/test"
        })
        String ok() {
            return "ok";
        }
    }
}
