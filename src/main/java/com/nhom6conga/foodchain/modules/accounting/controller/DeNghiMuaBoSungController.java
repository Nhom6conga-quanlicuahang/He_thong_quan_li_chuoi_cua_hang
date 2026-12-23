package com.nhom6conga.foodchain.modules.accounting.controller;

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
@RequestMapping("/accounting/de-nghi-mua-bo-sung")
public class DeNghiMuaBoSungController {
    private final NamedParameterJdbcTemplate jdbc;
    public DeNghiMuaBoSungController(NamedParameterJdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping
    public String index(Authentication authentication, Model model) {
        if (authentication == null || authentication.getAuthorities().stream().noneMatch(a -> "ROLE_ACCOUNTANT".equals(a.getAuthority())))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        model.addAttribute("requests", jdbc.queryForList("""
                SELECT dn.so_de_nghi AS soDeNghi,DATE_FORMAT(dn.ngay_de_nghi,'%d/%m/%Y %H:%i') AS ngayDeNghi,
                       ch.ten_cua_hang AS cuaHang,k.ten_kho AS khoNhan,tk.ten_dang_nhap AS nguoiGui,
                       dn.ly_do AS lyDo,sp.ma_san_pham_code AS maSanPham,sp.ten_san_pham AS sanPham,
                       dv.ten_don_vi AS donVi,ct.so_luong_de_nghi AS soLuong
                FROM de_nghi_nhap_hang dn JOIN kho k ON k.ma_kho=dn.ma_kho
                JOIN cua_hang ch ON ch.ma_cua_hang=k.ma_cua_hang
                JOIN tai_khoan tk ON tk.ma_tai_khoan=dn.ma_nguoi_de_nghi
                JOIN ct_de_nghi_nhap ct ON ct.ma_de_nghi=dn.ma_de_nghi
                JOIN san_pham sp ON sp.ma_san_pham=ct.ma_san_pham
                JOIN don_vi_tinh dv ON dv.ma_don_vi=sp.ma_don_vi
                WHERE dn.trang_thai='DA_TAO_DON' ORDER BY dn.ngay_de_nghi DESC
                """, Map.of()));
        model.addAttribute("currentPage", "purchase-review");
        return "accounting/de-nghi-mua-bo-sung";
    }
}
