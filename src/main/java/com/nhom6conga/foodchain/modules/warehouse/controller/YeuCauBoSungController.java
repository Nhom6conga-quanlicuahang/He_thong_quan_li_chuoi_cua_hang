package com.nhom6conga.foodchain.modules.warehouse.controller;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Map;

@Controller
@RequestMapping("/warehouse/yeu-cau-bo-sung")
public class YeuCauBoSungController {
    private final NamedParameterJdbcTemplate jdbc;
    public YeuCauBoSungController(NamedParameterJdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping
    public String index(Authentication auth, Model model) {
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> "ROLE_WAREHOUSE_MANAGER".equals(a.getAuthority())))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        var managedWarehouses=jdbc.queryForList("""
                SELECT DISTINCT k.ma_kho AS maKho,k.ten_kho AS tenKho
                FROM tai_khoan tk JOIN tai_khoan_vai_tro tv ON tv.ma_tai_khoan=tk.ma_tai_khoan
                JOIN vai_tro vt ON vt.ma_vai_tro=tv.ma_vai_tro
                JOIN kho k ON tv.pham_vi_loai='KHO' AND k.ma_kho=tv.ma_pham_vi
                WHERE tk.ten_dang_nhap=:username AND vt.ma_vai_tro_code='WAREHOUSE_MANAGER'
                  AND tk.trang_thai='HOAT_DONG' AND vt.trang_thai='HOAT_DONG' AND k.trang_thai='HOAT_DONG'
                ORDER BY k.ten_kho
                """,Map.of("username",auth.getName()));
        var managedIds=managedWarehouses.stream().map(w -> ((Number)w.get("maKho")).longValue()).toList();
        var requests = jdbc.queryForList("""
                SELECT dn.ma_de_nghi AS maDeNghi, dn.so_de_nghi AS soDeNghi,
                       DATE_FORMAT(dn.ngay_de_nghi,'%d/%m/%Y %H:%i') AS ngayDeNghi,
                       ch.ten_cua_hang AS cuaHang, k.ten_kho AS khoNhan,
                       tk.ten_dang_nhap AS nguoiGui, dn.ly_do AS lyDo,
                       sp.ma_san_pham AS idSanPham, dn.ma_kho AS maKhoNhan,
                       sp.ma_san_pham_code AS maSanPham, sp.ten_san_pham AS sanPham,
                       dv.ten_don_vi AS donVi, ct.so_luong_de_nghi AS soLuong, ct.ghi_chu AS ghiChuXuLy,
                       COALESCE((SELECT SUM(tk2.so_luong) FROM ton_kho tk2
                         JOIN kho k2 ON k2.ma_kho=tk2.ma_kho
                         WHERE tk2.ma_san_pham=sp.ma_san_pham AND k2.trang_thai='HOAT_DONG'
                           AND k2.ma_kho<>dn.ma_kho),0) AS tonKhoKhac
                FROM de_nghi_nhap_hang dn
                JOIN kho k ON k.ma_kho=dn.ma_kho
                JOIN cua_hang ch ON ch.ma_cua_hang=k.ma_cua_hang
                JOIN tai_khoan tk ON tk.ma_tai_khoan=dn.ma_nguoi_de_nghi
                JOIN ct_de_nghi_nhap ct ON ct.ma_de_nghi=dn.ma_de_nghi
                JOIN san_pham sp ON sp.ma_san_pham=ct.ma_san_pham
                JOIN don_vi_tinh dv ON dv.ma_don_vi=sp.ma_don_vi
                WHERE dn.trang_thai='CHO_DUYET'
                ORDER BY dn.ngay_de_nghi DESC,dn.ma_de_nghi DESC
                """, Map.of());
        for (Map<String, Object> request : requests) {
            var sources=jdbc.queryForList("""
                    SELECT k.ma_kho AS maKho,k.ten_kho AS tenKho,tk.ma_lo_hang AS maLoHang,
                           lh.ma_lo_code AS maLo,
                           GREATEST(tk.so_luong-COALESCE((SELECT SUM(ct2.so_luong_xuat)
                             FROM ct_dieu_chuyen ct2 JOIN phieu_dieu_chuyen dc2 ON dc2.ma_dieu_chuyen=ct2.ma_dieu_chuyen
                             WHERE dc2.ma_kho_xuat=tk.ma_kho AND ct2.ma_san_pham=tk.ma_san_pham
                               AND ((ct2.ma_lo_hang IS NULL AND tk.ma_lo_hang IS NULL) OR ct2.ma_lo_hang=tk.ma_lo_hang)
                               AND dc2.trang_thai IN ('CHO_DUYET','DA_DUYET')),0),0) AS soLuong
                    FROM ton_kho tk JOIN kho k ON k.ma_kho=tk.ma_kho
                    LEFT JOIN lo_hang lh ON lh.ma_lo_hang=tk.ma_lo_hang
                    WHERE tk.ma_san_pham=:product AND k.trang_thai='HOAT_DONG'
                      AND k.ma_kho<>:target AND tk.so_luong>0
                      AND (lh.ma_lo_hang IS NULL OR (lh.trang_thai='DANG_SU_DUNG' AND (lh.han_su_dung IS NULL OR lh.han_su_dung>=CURRENT_DATE)))
                      AND k.ma_kho IN (:managedWarehouses)
                    ORDER BY tk.so_luong DESC
                    """, new org.springframework.jdbc.core.namedparam.MapSqlParameterSource()
                    .addValue("product",request.get("idSanPham")).addValue("target",request.get("maKhoNhan"))
                    .addValue("managedWarehouses",managedIds.isEmpty()?java.util.List.of(-1L):managedIds));
            sources.removeIf(s -> ((java.math.BigDecimal)s.get("soLuong")).signum()<=0);
            sources.forEach(s -> {
                Object quantity=s.get("soLuong");
                if(quantity instanceof BigDecimal number) s.put("soLuongHienThi",number.stripTrailingZeros().toPlainString());
            });
            request.put("sources",sources);
            for(String field:java.util.List.of("soLuong","tonKhoKhac")) {
                Object value=request.get(field);
                if(value instanceof BigDecimal number) request.put(field+"HienThi",number.stripTrailingZeros().toPlainString());
            }
        }
        model.addAttribute("requests", requests);
        model.addAttribute("managedWarehouses",managedWarehouses);
        model.addAttribute("successMessage", model.getAttribute("successMessage"));
        model.addAttribute("errorMessage", model.getAttribute("errorMessage"));
        model.addAttribute("currentPage", "warehouse-replenishment");
        return "warehouse/yeu-cau-bo-sung";
    }

    @PostMapping("/{id}/dieu-chuyen")
    @Transactional
    public String transfer(Authentication auth, @org.springframework.web.bind.annotation.PathVariable long id,
                           @RequestParam long maKhoNguon, @RequestParam long maSanPham,
                           @RequestParam(required=false) Long maLoHang, @RequestParam BigDecimal soLuong,
                           RedirectAttributes redirect) {
        requireWarehouseManager(auth);
        var requestRows = jdbc.queryForList("SELECT ma_kho FROM de_nghi_nhap_hang WHERE ma_de_nghi=:id AND trang_thai='CHO_DUYET'", Map.of("id", id));
        if (requestRows.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Yêu cầu đã được xử lý.");
        long target = ((Number) requestRows.get(0).get("ma_kho")).longValue();
        if (target == maKhoNguon || soLuong == null || soLuong.signum() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kho hoặc số lượng điều chuyển không hợp lệ.");
        Integer inScope=jdbc.queryForObject("""
                SELECT COUNT(*) FROM tai_khoan tk JOIN tai_khoan_vai_tro tv ON tv.ma_tai_khoan=tk.ma_tai_khoan
                JOIN vai_tro vt ON vt.ma_vai_tro=tv.ma_vai_tro
                WHERE tk.ten_dang_nhap=:username AND vt.ma_vai_tro_code='WAREHOUSE_MANAGER'
                  AND tv.pham_vi_loai='KHO' AND tv.ma_pham_vi=:warehouse
                """,Map.of("username",auth.getName(),"warehouse",maKhoNguon),Integer.class);
        if(inScope==null||inScope==0) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Kho nguồn nằm ngoài phạm vi quản lý của bạn.");
        BigDecimal requested = jdbc.queryForObject("SELECT so_luong_de_nghi FROM ct_de_nghi_nhap WHERE ma_de_nghi=:id AND ma_san_pham=:product", Map.of("id",id,"product",maSanPham), BigDecimal.class);
        if (requested == null || soLuong.compareTo(requested) > 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Số lượng điều chuyển vượt yêu cầu của cửa hàng.");
        var stockParams = new org.springframework.jdbc.core.namedparam.MapSqlParameterSource().addValue("warehouse",maKhoNguon).addValue("product",maSanPham).addValue("lot",maLoHang);
        BigDecimal available = jdbc.queryForObject("SELECT COALESCE(SUM(so_luong),0) FROM ton_kho WHERE ma_kho=:warehouse AND ma_san_pham=:product AND ((:lot IS NULL AND ma_lo_hang IS NULL) OR ma_lo_hang=:lot)", stockParams, BigDecimal.class);
        if (available == null || available.compareTo(soLuong) < 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Kho nguồn không đủ số lượng đề nghị.");
        Long requester = jdbc.queryForObject("SELECT ma_nguoi_de_nghi FROM de_nghi_nhap_hang WHERE ma_de_nghi=:id", Map.of("id", id), Long.class);
        String code="DC-REQ-"+id+"-"+UUID.randomUUID().toString().substring(0,6).toUpperCase();
        jdbc.update("INSERT INTO phieu_dieu_chuyen(ma_kho_xuat,ma_kho_nhan,ma_yeu_cau_boi,so_phieu,trang_thai,ghi_chu) VALUES(:src,:dst,:account,:code,'CHO_DUYET',:note)",
                new org.springframework.jdbc.core.namedparam.MapSqlParameterSource().addValue("src",maKhoNguon).addValue("dst",target).addValue("account",requester).addValue("code",code).addValue("note","Từ yêu cầu bổ sung "+id));
        Long transferId=jdbc.queryForObject("SELECT LAST_INSERT_ID()",Map.of(),Long.class);
        jdbc.update("INSERT INTO ct_dieu_chuyen(ma_dieu_chuyen,ma_san_pham,ma_lo_hang,so_luong_xuat) VALUES(:id,:product,:lot,:qty)",
                new org.springframework.jdbc.core.namedparam.MapSqlParameterSource().addValue("id",transferId).addValue("product",maSanPham).addValue("lot",maLoHang).addValue("qty",soLuong));
        BigDecimal remaining = requested.subtract(soLuong);
        if (remaining.signum() > 0) {
            jdbc.update("UPDATE ct_de_nghi_nhap SET so_luong_de_nghi=:remaining,ghi_chu=CONCAT(COALESCE(ghi_chu,''),CASE WHEN COALESCE(ghi_chu,'')='' THEN '' ELSE ' | ' END,'Đã điều chuyển ',:moved,'; còn lại ',:remaining) WHERE ma_de_nghi=:id AND ma_san_pham=:product",
                    new org.springframework.jdbc.core.namedparam.MapSqlParameterSource().addValue("remaining",remaining).addValue("moved",soLuong).addValue("id",id).addValue("product",maSanPham));
            redirect.addFlashAttribute("successMessage","Đã tạo phiếu điều chuyển "+code+" từ kho nguồn đến kho cửa hàng cho "+soLuong.stripTrailingZeros().toPlainString()+". Yêu cầu còn "+remaining.stripTrailingZeros().toPlainString()+" cần xử lý tiếp.");
        } else {
            jdbc.update("UPDATE de_nghi_nhap_hang SET trang_thai='DA_DUYET' WHERE ma_de_nghi=:id AND trang_thai='CHO_DUYET'",Map.of("id",id));
            redirect.addFlashAttribute("successMessage","Đã tạo phiếu điều chuyển "+code+" đủ số lượng yêu cầu.");
        }
        return "redirect:/warehouse/yeu-cau-bo-sung";
    }

    @PostMapping("/{id}/het-nguon")
    @Transactional
    public String noSource(Authentication auth, @org.springframework.web.bind.annotation.PathVariable long id, RedirectAttributes redirect) {
        requireWarehouseManager(auth);
        int updated=jdbc.update("UPDATE de_nghi_nhap_hang SET trang_thai='DA_TAO_DON' WHERE ma_de_nghi=:id AND trang_thai='CHO_DUYET'",Map.of("id",id));
        if(updated==0) throw new ResponseStatusException(HttpStatus.CONFLICT,"Yêu cầu đã được xử lý.");
        redirect.addFlashAttribute("successMessage","Đã đánh dấu toàn chuỗi hết nguồn. Quản lý chuỗi và kế toán cần xử lý mua bổ sung.");
        return "redirect:/warehouse/yeu-cau-bo-sung";
    }

    private void requireWarehouseManager(Authentication auth) {
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> "ROLE_WAREHOUSE_MANAGER".equals(a.getAuthority())))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
}
