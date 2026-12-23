package com.nhom6conga.foodchain;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
class ModuleRoutesSmokeTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void warehousePagesRenderWithTheSharedFoodChainShell() throws Exception {
        assertOk("quanlykho", "WAREHOUSE_MANAGER",
                "/warehouse", "/warehouse/ton-kho", "/warehouse/lo-hang",
                "/warehouse/kiem-ke/danh-sach", "/warehouse/phieu-nhap/cho-duyet",
                "/warehouse/phieu-xuat/cho-duyet", "/warehouse/bao-cao/nhap-xuat-ton",
                "/warehouse/lich-su-ton-kho");

        assertOk("nhanvienkho", "WAREHOUSE_STAFF",
                "/warehouse-staff", "/warehouse-staff/phieu-nhap/tao-moi",
                "/warehouse-staff/phieu-nhap/danh-sach",
                "/warehouse-staff/phieu-xuat/tao-moi",
                "/warehouse-staff/phieu-xuat/danh-sach",
                "/warehouse-staff/kiem-ke/ke-hoach");

        assertSharedShell("quanlykho", "WAREHOUSE_MANAGER", "/warehouse");
        assertSharedShell("nhanvienkho", "WAREHOUSE_STAFF", "/warehouse-staff");
    }

    @Test
    void allModulePagesRenderSuccessfully() throws Exception {
        assertOk("admin", "SUPER_ADMIN",
                "/admin", "/admin/accounts", "/admin/roles", "/admin/chain",
                "/admin/areas", "/admin/stores", "/admin/categories",
                "/admin/units", "/admin/activity-logs", "/admin/backups");

        assertOk("giamdoc", "DIRECTOR",
                "/director/reports/revenue", "/director/reports/profit",
                "/director/reports/expense", "/director/reports/supplier-debt",
                "/director/branch-comparison", "/director/monitoring",
                "/director/approvals",
                "/accounting", "/accounting/phieu-thu", "/accounting/phieu-chi",
                "/accounting/de-nghi-chi-phi", "/accounting/cong-no-ncc",
                "/accounting/thanh-toan-ncc", "/accounting/ke-hoach-doanh-thu");

        assertOk("quanlychuoi", "CHAIN_MANAGER",
                "/chain/inventory", "/chain/profit", "/chain/orders",
                "/chain/transfers", "/chain/prices", "/chain/promotions",
                "/chain/purchase-requests", "/chain/operations");

        assertOk("ql_haichau", "STORE_MANAGER",
                "/store", "/store/employees/page", "/store/shifts/page",
                "/store/inventory/page", "/store/products/page",
                "/store/proposals/page", "/store/equipment-reports/page",
                "/store/employees", "/store/shifts", "/store/inventory",
                "/store/products/sales-analysis?tuNgay=2026-12-01&denNgay=2026-12-20",
                "/store/proposals", "/store/equipment-reports");

        assertOk("quanlykho", "WAREHOUSE_MANAGER",
                "/warehouse", "/warehouse/ton-kho", "/warehouse/lo-hang",
                "/warehouse/kiem-ke/danh-sach", "/warehouse/phieu-nhap/cho-duyet",
                "/warehouse/phieu-xuat/cho-duyet", "/warehouse/bao-cao/nhap-xuat-ton",
                "/warehouse/lich-su-ton-kho");

        assertOk("nhanvienkho", "WAREHOUSE_STAFF",
                "/warehouse-staff", "/warehouse-staff/phieu-nhap/tao-moi",
                "/warehouse-staff/phieu-nhap/danh-sach",
                "/warehouse-staff/phieu-xuat/tao-moi",
                "/warehouse-staff/phieu-xuat/danh-sach",
                "/warehouse-staff/kiem-ke/ke-hoach");

        assertOk("nhanvien_hc", "CASHIER",
                "/cashier", "/cashier/api/session", "/cashier/api/products/catalog",
                "/cashier/api/invoices/recent");

        assertOk("khachhang01", "CUSTOMER", "/customer");

        assertOk("ketoan", "ACCOUNTANT",
                "/accounting", "/accounting/phieu-thu", "/accounting/phieu-chi",
                "/accounting/de-nghi-chi-phi", "/accounting/cong-no-ncc",
                "/accounting/thanh-toan-ncc", "/accounting/ke-hoach-doanh-thu");
    }

    private void assertOk(String username, String role, String... urls) throws Exception {
        for (String url : urls) {
            MvcResult res = mockMvc.perform(get(url).with(auth(username, role))).andReturn();
            int status = res.getResponse().getStatus();
            String body = res.getResponse().getContentAsString();
            assertEquals(200, status, "Expected 200 for " + username + " -> " + url + ", got " + status + " body=" + body.substring(0, Math.min(300, body.length())));
            assertFalse(body.isBlank(), "Blank body for " + url);
        }
    }

    private void assertSharedShell(String username, String role, String url) throws Exception {
        MvcResult result = mockMvc.perform(get(url).with(auth(username, role))).andReturn();
        String body = result.getResponse().getContentAsString();

        assertTrue(body.contains("fc-sidebar sidebar-wrapper"), "Missing shared sidebar for " + url);
        assertTrue(body.contains("fc-header topbar"), "Missing shared header for " + url);
        assertTrue(body.contains("fc-footer"), "Missing shared footer for " + url);
    }

    private RequestPostProcessor auth(String username, String role) {
        return request -> {
            var auth = new UsernamePasswordAuthenticationToken(
                    username,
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
}
