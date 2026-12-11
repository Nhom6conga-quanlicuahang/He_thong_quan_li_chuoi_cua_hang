package com.nhom6conga.foodchain.modules.admin.controller;

import com.nhom6conga.foodchain.modules.admin.service.KhuVucAdminService;
import com.nhom6conga.foodchain.modules.store.entity.CuaHang;
import com.nhom6conga.foodchain.modules.store.service.CuaHangService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ExtendedModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuaHangAdminControllerTest {

    @Mock
    private CuaHangService cuaHangService;

    @Mock
    private KhuVucAdminService khuVucAdminService;

    @InjectMocks
    private CuaHangAdminController controller;

    private final Authentication auth =
            new UsernamePasswordAuthenticationToken("admin", "password");

    @Test
    void danhSachMacDinhHienThiTatCaCuaHang() {
        List<CuaHang> stores = List.of(new CuaHang());
        when(cuaHangService.layDanhSach()).thenReturn(stores);
        var model = new ExtendedModelMap();

        String view = controller.danhSach(auth, null, null, model);

        assertEquals("admin/cua-hang", view);
        assertEquals("admin", model.get("username"));
        assertEquals(stores, model.get("cuaHangs"));
    }

    @Test
    void danhSachTimKiemTheoTuKhoa() {
        List<CuaHang> stores = List.of(new CuaHang());
        when(cuaHangService.timKiem("FC-01")).thenReturn(stores);
        var model = new ExtendedModelMap();

        String view = controller.danhSach(auth, "FC-01", null, model);

        assertEquals("admin/cua-hang", view);
        assertEquals(stores, model.get("cuaHangs"));
        assertEquals("FC-01", model.get("tuKhoa"));
    }

    @Test
    void danhSachLocTheoTrangThaiKhongHopLeTraVeThongBaoLoiVaDanhSachMacDinh() {
        List<CuaHang> stores = List.of(new CuaHang());
        when(cuaHangService.locTheoTrangThai("SAI"))
                .thenThrow(new IllegalArgumentException("Trạng thái cửa hàng không hợp lệ."));
        when(cuaHangService.layDanhSach()).thenReturn(stores);
        var model = new ExtendedModelMap();

        String view = controller.danhSach(auth, null, "SAI", model);

        assertEquals("admin/cua-hang", view);
        assertEquals("Trạng thái cửa hàng không hợp lệ.", model.get("errorMessage"));
        assertEquals(stores, model.get("cuaHangs"));
    }
}
