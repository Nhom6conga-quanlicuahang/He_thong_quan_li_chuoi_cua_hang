package com.nhom6conga.foodchain.modules.warehouse_staff.controller;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@Controller
@RequestMapping("/warehouse-staff/dieu-chuyen")
public class DieuChuyenNhanVienKhoController {
    private final NamedParameterJdbcTemplate jdbc;
    public DieuChuyenNhanVienKhoController(NamedParameterJdbcTemplate jdbc) { this.jdbc=jdbc; }

    @GetMapping
    public String danhSach(Authentication auth, Model model) {
        if (auth==null || auth.getAuthorities().stream().noneMatch(a -> "ROLE_WAREHOUSE_STAFF".equals(a.getAuthority())))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        var rows=jdbc.queryForList("""
                SELECT dc.so_phieu AS soPhieu,dc.trang_thai AS trangThai,
                       kx.ten_kho AS khoXuat,kn.ten_kho AS khoNhan,
                       DATE_FORMAT(dc.tao_luc,'%d/%m/%Y %H:%i') AS taoLuc,
                       sp.ma_san_pham_code AS maSanPham,sp.ten_san_pham AS sanPham,
                       ct.so_luong_xuat AS soLuong,dv.ten_don_vi AS donVi,lh.ma_lo_code AS maLo
                FROM tai_khoan tk
                JOIN tai_khoan_vai_tro tv ON tv.ma_tai_khoan=tk.ma_tai_khoan AND tv.pham_vi_loai='KHO'
                JOIN phieu_dieu_chuyen dc ON dc.ma_kho_xuat=tv.ma_pham_vi OR dc.ma_kho_nhan=tv.ma_pham_vi
                JOIN kho kx ON kx.ma_kho=dc.ma_kho_xuat JOIN kho kn ON kn.ma_kho=dc.ma_kho_nhan
                JOIN ct_dieu_chuyen ct ON ct.ma_dieu_chuyen=dc.ma_dieu_chuyen
                JOIN san_pham sp ON sp.ma_san_pham=ct.ma_san_pham JOIN don_vi_tinh dv ON dv.ma_don_vi=sp.ma_don_vi
                LEFT JOIN lo_hang lh ON lh.ma_lo_hang=ct.ma_lo_hang
                WHERE tk.ten_dang_nhap=:username AND dc.trang_thai IN ('CHO_DUYET','DA_DUYET','DANG_VAN_CHUYEN')
                ORDER BY dc.tao_luc DESC,dc.ma_dieu_chuyen DESC
                """, Map.of("username",auth.getName()));
        model.addAttribute("transfers",rows);
        model.addAttribute("currentPage","warehouse-transfers");
        return "warehouse_staff/dieu-chuyen";
    }
}
