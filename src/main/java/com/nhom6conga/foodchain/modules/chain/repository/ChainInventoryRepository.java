package com.nhom6conga.foodchain.modules.chain.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class ChainInventoryRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public ChainInventoryRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private MapSqlParameterSource scopeParams(boolean all, List<Long> areas) {
        return new MapSqlParameterSource()
                .addValue("xemToanChuoi", all)
                .addValue("maKhuVucList",
                        areas == null || areas.isEmpty() ? List.of(-1L) : areas);
    }

    // ==================== TỒN KHO ====================


    public List<Map<String, Object>> getInventory(
            boolean all, List<Long> areas, String keyword,
            Long areaId, Long storeId, Long warehouseId, Long categoryId,
            String status, Integer expiryDays, String sort) {

        String sql = """
            SELECT kv.ma_khu_vuc AS maKhuVuc,
                   kv.ten_khu_vuc AS tenKhuVuc,
                   ch.ma_cua_hang AS maCuaHang,
                   ch.ten_cua_hang AS tenCuaHang,
                   k.ma_kho AS maKho,
                   k.ten_kho AS tenKho,
                   sp.ma_san_pham AS maSanPhamId,
                   sp.ma_san_pham_code AS maSanPham,
                   sp.ten_san_pham AS tenSanPham,
                   dm.ten_danh_muc AS tenDanhMuc,
                   dv.ten_don_vi AS donVi,
                   COALESCE(SUM(tk.so_luong), 0) AS soLuongTon,
                   sp.muc_ton_toi_thieu AS mucTonToiThieu,
                   MIN(CASE WHEN tk.so_luong > 0 AND lh.han_su_dung IS NOT NULL
                            THEN lh.han_su_dung END) AS hanGanNhatRaw,
                   DATE_FORMAT(MIN(CASE WHEN tk.so_luong > 0 AND lh.han_su_dung IS NOT NULL
                            THEN lh.han_su_dung END), '%d/%m/%Y') AS hanSuDungGanNhat,
                   CASE
                     WHEN MIN(CASE WHEN tk.so_luong > 0 AND lh.han_su_dung IS NOT NULL
                                   THEN lh.han_su_dung END) < CURRENT_DATE THEN 'HET_HAN'
                     WHEN MIN(CASE WHEN tk.so_luong > 0 AND lh.han_su_dung IS NOT NULL
                                   THEN lh.han_su_dung END)
                          <= DATE_ADD(CURRENT_DATE, INTERVAL COALESCE(:expiryDays, 30) DAY)
                          THEN 'SAP_HET_HAN'
                     WHEN COALESCE(SUM(tk.so_luong), 0) <= sp.muc_ton_toi_thieu THEN 'TON_THAP'
                     ELSE 'BINH_THUONG'
                   END AS tinhTrang
            FROM ton_kho tk
            JOIN kho k ON tk.ma_kho = k.ma_kho
            JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
            JOIN khu_vuc kv ON ch.ma_khu_vuc = kv.ma_khu_vuc
            JOIN san_pham sp ON tk.ma_san_pham = sp.ma_san_pham
            JOIN danh_muc_san_pham dm ON sp.ma_danh_muc = dm.ma_danh_muc
            JOIN don_vi_tinh dv ON sp.ma_don_vi = dv.ma_don_vi
            LEFT JOIN lo_hang lh ON tk.ma_lo_hang = lh.ma_lo_hang
            WHERE (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList))
              AND (:keyword = '' OR sp.ma_san_pham_code LIKE CONCAT('%', :keyword, '%')
                   OR sp.ten_san_pham LIKE CONCAT('%', :keyword, '%')
                   OR ch.ten_cua_hang LIKE CONCAT('%', :keyword, '%')
                   OR k.ten_kho LIKE CONCAT('%', :keyword, '%'))
              AND (:areaId IS NULL OR kv.ma_khu_vuc = :areaId)
              AND (:storeId IS NULL OR ch.ma_cua_hang = :storeId)
              AND (:warehouseId IS NULL OR k.ma_kho = :warehouseId)
              AND (:categoryId IS NULL OR sp.ma_danh_muc = :categoryId)
            GROUP BY kv.ma_khu_vuc, kv.ten_khu_vuc, ch.ma_cua_hang, ch.ten_cua_hang,
                     k.ma_kho, k.ten_kho, sp.ma_san_pham, sp.ma_san_pham_code,
                     sp.ten_san_pham, dm.ten_danh_muc, dv.ten_don_vi, sp.muc_ton_toi_thieu
            HAVING (:status = '' OR tinhTrang = :status)
            ORDER BY
              CASE WHEN :sort = 'TON_TANG' THEN soLuongTon END ASC,
              CASE WHEN :sort = 'TON_GIAM' THEN soLuongTon END DESC,
              CASE WHEN :sort = 'HAN_TANG' THEN hanGanNhatRaw END ASC,
              tenKhuVuc, tenCuaHang, tenSanPham
            """;

        MapSqlParameterSource params = scopeParams(all, areas)
                .addValue("keyword", keyword == null ? "" : keyword.trim())
                .addValue("areaId", areaId).addValue("storeId", storeId)
                .addValue("warehouseId", warehouseId).addValue("categoryId", categoryId)
                .addValue("status", status == null ? "" : status)
                .addValue("expiryDays", expiryDays == null ? 30 : expiryDays)
                .addValue("sort", sort == null ? "" : sort);
        return jdbc.queryForList(sql, params);
    }

    public Map<String, List<Map<String, Object>>> getInventoryFilterOptions(
            boolean all, List<Long> areas) {
        MapSqlParameterSource p = scopeParams(all, areas);
        String where = " WHERE (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList)) ";
        Map<String, List<Map<String, Object>>> result = new java.util.LinkedHashMap<>();
        result.put("regions", jdbc.queryForList("""
            SELECT DISTINCT kv.ma_khu_vuc AS id, kv.ten_khu_vuc AS name
            FROM khu_vuc kv JOIN cua_hang ch ON ch.ma_khu_vuc=kv.ma_khu_vuc
            JOIN kho k ON k.ma_cua_hang=ch.ma_cua_hang
            """ + where + " ORDER BY name", p));
        result.put("stores", jdbc.queryForList("""
            SELECT DISTINCT ch.ma_cua_hang AS id, ch.ten_cua_hang AS name,
                   kv.ma_khu_vuc AS regionId
            FROM cua_hang ch JOIN khu_vuc kv ON ch.ma_khu_vuc=kv.ma_khu_vuc
            JOIN kho k ON k.ma_cua_hang=ch.ma_cua_hang
            """ + where + " ORDER BY name", p));
        result.put("warehouses", jdbc.queryForList("""
            SELECT k.ma_kho AS id, k.ten_kho AS name, ch.ma_cua_hang AS storeId,
                   kv.ma_khu_vuc AS regionId
            FROM kho k JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang
            JOIN khu_vuc kv ON ch.ma_khu_vuc=kv.ma_khu_vuc
            """ + where + " ORDER BY name", p));
        result.put("categories", jdbc.queryForList("""
            SELECT DISTINCT dm.ma_danh_muc AS id, dm.ten_danh_muc AS name
            FROM danh_muc_san_pham dm JOIN san_pham sp ON sp.ma_danh_muc=dm.ma_danh_muc
            JOIN ton_kho tk ON tk.ma_san_pham=sp.ma_san_pham
            JOIN kho k ON tk.ma_kho=k.ma_kho JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang
            JOIN khu_vuc kv ON ch.ma_khu_vuc=kv.ma_khu_vuc
            """ + where + " ORDER BY name", p));
        return result;
    }

    public Map<String, Object> getInventoryDetail(
            long productId, long warehouseId, boolean all, List<Long> areas) {
        MapSqlParameterSource p = scopeParams(all, areas)
                .addValue("productId", productId).addValue("warehouseId", warehouseId);
        String scope = " AND (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList)) ";
        List<Map<String,Object>> header = jdbc.queryForList("""
            SELECT sp.ma_san_pham_code AS maSanPham, sp.ten_san_pham AS tenSanPham,
                   dm.ten_danh_muc AS tenDanhMuc, dv.ten_don_vi AS donVi,
                   kv.ten_khu_vuc AS tenKhuVuc, ch.ten_cua_hang AS tenCuaHang,
                   k.ten_kho AS tenKho, COALESCE(SUM(tk.so_luong),0) AS soLuongTon,
                   sp.muc_ton_toi_thieu AS mucTonToiThieu
            FROM ton_kho tk JOIN san_pham sp ON tk.ma_san_pham=sp.ma_san_pham
            JOIN danh_muc_san_pham dm ON sp.ma_danh_muc=dm.ma_danh_muc
            JOIN don_vi_tinh dv ON sp.ma_don_vi=dv.ma_don_vi
            JOIN kho k ON tk.ma_kho=k.ma_kho JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang
            JOIN khu_vuc kv ON ch.ma_khu_vuc=kv.ma_khu_vuc
            WHERE sp.ma_san_pham=:productId AND k.ma_kho=:warehouseId
            """ + scope + """
            GROUP BY sp.ma_san_pham, sp.ma_san_pham_code, sp.ten_san_pham,
                     dm.ten_danh_muc, dv.ten_don_vi, kv.ten_khu_vuc,
                     ch.ten_cua_hang, k.ten_kho, sp.muc_ton_toi_thieu
            """, p);
        if (header.isEmpty()) return null;

        List<Map<String,Object>> lots = jdbc.queryForList("""
            SELECT COALESCE(lh.ma_lo_code, 'Không quản lý lô') AS maLoHang,
                   DATE_FORMAT(lh.ngay_nhap, '%d/%m/%Y') AS ngayNhap,
                   DATE_FORMAT(lh.han_su_dung, '%d/%m/%Y') AS hanSuDung,
                   tk.so_luong AS soLuong,
                   CASE WHEN lh.han_su_dung < CURRENT_DATE THEN 'Đã hết hạn'
                        WHEN lh.han_su_dung <= DATE_ADD(CURRENT_DATE, INTERVAL 30 DAY)
                             THEN 'Sắp hết hạn' ELSE 'Còn hạn' END AS trangThai
            FROM ton_kho tk LEFT JOIN lo_hang lh ON tk.ma_lo_hang=lh.ma_lo_hang
            WHERE tk.ma_san_pham=:productId AND tk.ma_kho=:warehouseId
            ORDER BY lh.han_su_dung IS NULL, lh.han_su_dung
            """, p);
        List<Map<String,Object>> movements = jdbc.queryForList("""
            SELECT bd.loai_bien_dong AS loaiBienDong, bd.so_luong_thay_doi AS soLuongThayDoi,
                   bd.ton_sau AS tonSau, bd.loai_chung_tu AS loaiChungTu,
                   bd.ma_chung_tu AS maChungTu,
                   DATE_FORMAT(bd.thoi_diem, '%d/%m/%Y %H:%i') AS thoiDiem,
                   COALESCE(lh.ma_lo_code, '—') AS maLoHang
            FROM bien_dong_ton_kho bd LEFT JOIN lo_hang lh ON bd.ma_lo_hang=lh.ma_lo_hang
            JOIN kho k ON bd.ma_kho=k.ma_kho JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang
            JOIN khu_vuc kv ON ch.ma_khu_vuc=kv.ma_khu_vuc
            WHERE bd.ma_san_pham=:productId AND bd.ma_kho=:warehouseId
            """ + scope + " ORDER BY bd.thoi_diem DESC, bd.ma_bien_dong DESC LIMIT 30", p);
        Map<String,Object> result = new java.util.LinkedHashMap<>();
        result.put("header", header.get(0)); result.put("lots", lots);
        result.put("movements", movements);
        return result;
    }

}
