package com.nhom6conga.foodchain.modules.admin.service;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminDashboardService {

    private final NamedParameterJdbcTemplate jdbc;

    public AdminDashboardService(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> loadDashboardSummary() {
        Map<String, Object> summary = new HashMap<>();

        Long totalStores = countQuery("SELECT COUNT(*) FROM cua_hang");
        Long activeStores = countQuery("SELECT COUNT(*) FROM cua_hang WHERE trang_thai = 'HOAT_DONG'");
        Long pausedStores = countQuery("SELECT COUNT(*) FROM cua_hang WHERE trang_thai = 'TAM_NGUNG'");
        Long closedStores = countQuery("SELECT COUNT(*) FROM cua_hang WHERE trang_thai = 'DONG_CUA'");

        Long totalEmployees = countQuery("SELECT COUNT(*) FROM nhan_vien WHERE trang_thai = 'DANG_LAM'");
        Long totalOrders = countQuery("SELECT COUNT(*) FROM hoa_don WHERE trang_thai <> 'DA_HUY'");
        Long totalProducts = countQuery("SELECT COUNT(*) FROM san_pham WHERE trang_thai = 'DANG_KINH_DOANH'");
        Long activeAccounts = countQuery("SELECT COUNT(*) FROM tai_khoan WHERE trang_thai = 'HOAT_DONG'");

        List<Map<String, Object>> storeStatuses = jdbc.queryForList("""
                SELECT ch.ma_cua_hang AS id,
                       ch.ma_cua_hang_code AS code,
                       ch.ten_cua_hang AS name,
                       COALESCE(kv.ten_khu_vuc, 'Chưa gán') AS areaName,
                       ch.trang_thai AS status,
                       (SELECT COUNT(*) FROM nhan_vien nv WHERE nv.ma_cua_hang = ch.ma_cua_hang AND nv.trang_thai = 'DANG_LAM') AS staffCount,
                       (SELECT COUNT(*) FROM hoa_don hd WHERE hd.ma_cua_hang = ch.ma_cua_hang AND hd.trang_thai <> 'DA_HUY') AS orderCount
                FROM cua_hang ch
                LEFT JOIN khu_vuc kv ON kv.ma_khu_vuc = ch.ma_khu_vuc
                ORDER BY ch.ten_cua_hang
                """, Collections.emptyMap());

        List<Map<String, Object>> orderTrend = jdbc.queryForList("""
                SELECT DATE(ngay_lap) AS orderDate,
                       DATE_FORMAT(ngay_lap, '%d/%m') AS label,
                       COUNT(*) AS orderCount
                FROM hoa_don
                WHERE trang_thai <> 'DA_HUY'
                GROUP BY DATE(ngay_lap), DATE_FORMAT(ngay_lap, '%d/%m')
                ORDER BY DATE(ngay_lap) ASC
                LIMIT 14
                """, Collections.emptyMap());

        List<Map<String, Object>> recentActivities = jdbc.queryForList("""
                SELECT nk.ma_nhat_ky AS id,
                       COALESCE(tk.ten_dang_nhap, 'Hệ thống') AS actor,
                       nk.hanh_dong AS action,
                       nk.doi_tuong AS target,
                       nk.ma_doi_tuong AS targetId,
                       nk.tao_luc AS createdAt
                FROM nhat_ky_hoat_dong nk
                LEFT JOIN tai_khoan tk ON tk.ma_tai_khoan = nk.ma_tai_khoan
                ORDER BY nk.tao_luc DESC
                LIMIT 8
                """, Collections.emptyMap());

        summary.put("totalStores", totalStores);
        summary.put("activeStores", activeStores);
        summary.put("pausedStores", pausedStores);
        summary.put("closedStores", closedStores);
        summary.put("totalEmployees", totalEmployees);
        summary.put("totalOrders", totalOrders);
        summary.put("totalProducts", totalProducts);
        summary.put("activeAccounts", activeAccounts);
        summary.put("storeStatuses", storeStatuses);
        summary.put("orderTrend", orderTrend);
        summary.put("recentActivities", recentActivities);
        return summary;
    }

    private Long countQuery(String sql) {
        Long value = jdbc.queryForObject(sql, Collections.emptyMap(), Long.class);
        return value != null ? value : 0L;
    }
}
