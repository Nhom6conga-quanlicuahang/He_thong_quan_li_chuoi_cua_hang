package com.nhom6conga.foodchain.accounting;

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
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
class KeHoachDoanhThuPageTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void rendersRevenuePlanOverviewAndReadableTable() throws Exception {
        var response = mockMvc.perform(get("/accounting/ke-hoach-doanh-thu")
                        .with(authenticatedAs("ketoan", "ACCOUNTANT")))
                .andReturn()
                .getResponse();
        String body = response.getContentAsString();

        assertEquals(200, response.getStatus());
        assertTrue(body.contains("Tổng kế hoạch"));
        assertTrue(body.contains("Chờ phê duyệt"));
        assertTrue(body.contains("Danh sách kế hoạch"));
        assertTrue(body.contains("Mục tiêu doanh thu"));
        assertTrue(body.contains("Thêm kế hoạch"));
    }

    @Test
    void directorCanViewReceiptsWithoutAccountingWriteControls() throws Exception {
        var response = mockMvc.perform(get("/accounting/phieu-thu")
                        .with(authenticatedAs("giamdoc", "DIRECTOR")))
                .andReturn()
                .getResponse();
        String body = response.getContentAsString();

        assertEquals(200, response.getStatus());
        assertTrue(body.contains("Quản lý phiếu thu"));
        assertTrue(body.contains("Số phiếu"));
        assertFalse(body.contains("Thêm phiếu thu"));
        assertFalse(body.contains("Sửa"));
        assertFalse(body.contains("Thao tác"));
    }

    @Test
    void directorCanRejectProposalWithRequiredReason() throws Exception {
        var response = mockMvc.perform(get("/director/approvals")
                        .with(authenticatedAs("giamdoc", "DIRECTOR")))
                .andReturn()
                .getResponse();
        String body = response.getContentAsString();

        assertEquals(200, response.getStatus());
        assertTrue(body.contains("Lý do từ chối"));
        assertTrue(body.contains("name=\"lyDo\""));
        assertTrue(body.contains("maxlength=\"1000\""));
    }

    private RequestPostProcessor authenticatedAs(String username, String role) {
        return request -> {
            var authentication = new UsernamePasswordAuthenticationToken(
                    username,
                    "password",
                    List.of(new SimpleGrantedAuthority("ROLE_" + role)));
            var session = new MockHttpSession();
            session.setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    new SecurityContextImpl(authentication));
            request.setSession(session);
            return request;
        };
    }
}
