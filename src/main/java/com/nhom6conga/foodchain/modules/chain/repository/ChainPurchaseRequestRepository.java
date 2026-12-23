package com.nhom6conga.foodchain.modules.chain.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public class ChainPurchaseRequestRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public ChainPurchaseRequestRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private MapSqlParameterSource scopeParams(boolean all, List<Long> areas) {
        return new MapSqlParameterSource()
                .addValue("xemToanChuoi", all)
                .addValue("maKhuVucList", areas == null || areas.isEmpty()
                        ? List.of(-1L) : areas);
    }

    public List<Map<String, Object>> findAll(
            boolean all, List<Long> areas, String keyword, String status,
            LocalDateTime from, LocalDateTime to) {

        String sql = """
            SELECT dn.ma_de_nghi AS maDeNghi,
                   dn.so_de_nghi AS soDeNghi,
                   DATE_FORMAT(dn.ngay_de_nghi, '%d/%m/%Y %H:%i') AS ngayDeNghi,
                   kv.ten_khu_vuc AS tenKhuVuc,
                   ch.ten_cua_hang AS tenCuaHang,
                   k.ten_kho AS tenKho,
                   tk.ten_dang_nhap AS nguoiDeNghi,
                   dn.trang_thai AS trangThai,
                   dn.ly_do AS lyDo,
                   COUNT(ct.ma_ct_de_nghi) AS soDongHang,
                   COALESCE(SUM(ct.so_luong_de_nghi), 0) AS tongSoLuong
            FROM de_nghi_nhap_hang dn
            JOIN kho k ON dn.ma_kho = k.ma_kho
            JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
            JOIN khu_vuc kv ON ch.ma_khu_vuc = kv.ma_khu_vuc
            JOIN tai_khoan tk ON dn.ma_nguoi_de_nghi = tk.ma_tai_khoan
            LEFT JOIN ct_de_nghi_nhap ct ON dn.ma_de_nghi = ct.ma_de_nghi
            WHERE (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList))
              AND (:keyword = '' OR dn.so_de_nghi LIKE :keywordLike
                   OR ch.ten_cua_hang LIKE :keywordLike
                   OR k.ten_kho LIKE :keywordLike OR tk.ten_dang_nhap LIKE :keywordLike)
              AND (:status = '' OR dn.trang_thai = :status)
              AND (:fromDate IS NULL OR dn.ngay_de_nghi >= :fromDate)
              AND (:toDate IS NULL OR dn.ngay_de_nghi < :toDate)
            GROUP BY dn.ma_de_nghi, dn.so_de_nghi, dn.ngay_de_nghi,
                     kv.ten_khu_vuc, ch.ten_cua_hang, k.ten_kho,
                     tk.ten_dang_nhap, dn.trang_thai, dn.ly_do
            ORDER BY dn.ngay_de_nghi DESC, dn.ma_de_nghi DESC
            """;

        String safeKeyword = keyword == null ? "" : keyword.trim();
        MapSqlParameterSource params = scopeParams(all, areas)
                .addValue("keyword", safeKeyword)
                .addValue("keywordLike", "%" + safeKeyword + "%")
                .addValue("status", status == null ? "" : status)
                .addValue("fromDate", from)
                .addValue("toDate", to);
        List<Map<String, Object>> rows = jdbc.queryForList(sql, params);
        rows.forEach(row -> normalizeQuantity(row, "tongSoLuong"));
        return rows;
    }

    public Map<String, Object> findDetailHeader(long requestId, boolean all, List<Long> areas) {
        String sql = """
            SELECT dn.ma_de_nghi AS maDeNghi, dn.so_de_nghi AS soDeNghi,
                   DATE_FORMAT(dn.ngay_de_nghi, '%d/%m/%Y %H:%i') AS ngayDeNghi,
                   kv.ten_khu_vuc AS tenKhuVuc, ch.ten_cua_hang AS tenCuaHang,
                   k.ten_kho AS tenKho, tk.ten_dang_nhap AS nguoiDeNghi,
                   dn.trang_thai AS trangThai, dn.ly_do AS lyDo
            FROM de_nghi_nhap_hang dn
            JOIN kho k ON dn.ma_kho = k.ma_kho
            JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
            JOIN khu_vuc kv ON ch.ma_khu_vuc = kv.ma_khu_vuc
            JOIN tai_khoan tk ON dn.ma_nguoi_de_nghi = tk.ma_tai_khoan
            WHERE dn.ma_de_nghi = :requestId
              AND (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList))
            """;
        List<Map<String, Object>> rows = jdbc.queryForList(sql,
                scopeParams(all, areas).addValue("requestId", requestId));
        return rows.isEmpty() ? null : rows.get(0);
    }

    public List<Map<String, Object>> findDetailItems(long requestId) {
        String sql = """
            SELECT sp.ma_san_pham_code AS maSanPham, sp.ten_san_pham AS tenSanPham,
                   dv.ten_don_vi AS donViTinh, ct.so_luong_de_nghi AS soLuongDeNghi,
                   ct.ghi_chu AS ghiChu
            FROM ct_de_nghi_nhap ct
            JOIN san_pham sp ON ct.ma_san_pham = sp.ma_san_pham
            JOIN don_vi_tinh dv ON sp.ma_don_vi = dv.ma_don_vi
            WHERE ct.ma_de_nghi = :requestId ORDER BY sp.ten_san_pham
            """;
        List<Map<String, Object>> rows = jdbc.queryForList(sql, new MapSqlParameterSource("requestId", requestId));
        rows.forEach(row -> normalizeQuantity(row, "soLuongDeNghi"));
        return rows;
    }

    private void normalizeQuantity(Map<String, Object> row, String field) {
        Object value = row.get(field);
        if (value instanceof BigDecimal number) row.put(field, number.stripTrailingZeros().toPlainString());
    }

    public List<Map<String, Object>> findAvailableWarehouses(boolean all, List<Long> areas) {
        String sql = """
            SELECT k.ma_kho AS maKho, k.ten_kho AS tenKho,
                   ch.ten_cua_hang AS tenCuaHang, kv.ten_khu_vuc AS tenKhuVuc
            FROM kho k
            JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
            JOIN khu_vuc kv ON kv.ma_khu_vuc = ch.ma_khu_vuc
            WHERE k.trang_thai = 'HOAT_DONG'
              AND ch.trang_thai = 'HOAT_DONG'
              AND (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList))
            ORDER BY kv.ten_khu_vuc, ch.ten_cua_hang, k.ten_kho
            """;
        return jdbc.queryForList(sql, scopeParams(all, areas));
    }

    public List<Map<String, Object>> findAvailableProducts() {
        String sql = """
            SELECT sp.ma_san_pham AS maSanPhamId,
                   sp.ma_san_pham_code AS maSanPham,
                   sp.ten_san_pham AS tenSanPham,
                   dv.ten_don_vi AS donViTinh
            FROM san_pham sp
            JOIN don_vi_tinh dv ON dv.ma_don_vi = sp.ma_don_vi
            WHERE sp.trang_thai = 'DANG_KINH_DOANH'
            ORDER BY sp.ten_san_pham
            """;
        return jdbc.getJdbcTemplate().queryForList(sql);
    }

    public boolean warehouseBelongsToScope(long warehouseId, boolean all, List<Long> areas) {
        String sql = """
            SELECT COUNT(*)
            FROM kho k
            JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
            JOIN khu_vuc kv ON kv.ma_khu_vuc = ch.ma_khu_vuc
            WHERE k.ma_kho = :warehouseId
              AND k.trang_thai = 'HOAT_DONG'
              AND ch.trang_thai = 'HOAT_DONG'
              AND (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList))
            """;
        Integer count = jdbc.queryForObject(sql,
                scopeParams(all, areas).addValue("warehouseId", warehouseId), Integer.class);
        return count != null && count > 0;
    }

    public List<Long> findActiveProductIds(List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) return List.of();
        return jdbc.queryForList("""
                SELECT ma_san_pham FROM san_pham
                WHERE trang_thai = 'DANG_KINH_DOANH'
                  AND ma_san_pham IN (:productIds)
                """, new MapSqlParameterSource("productIds", productIds), Long.class);
    }

    public long insertRequest(long warehouseId, long accountId, String requestCode, String reason) {
        String sql = """
            INSERT INTO de_nghi_nhap_hang
                (ma_kho, ma_nguoi_de_nghi, so_de_nghi, ngay_de_nghi, trang_thai, ly_do)
            VALUES (:warehouseId, :accountId, :requestCode, NOW(), 'CHO_DUYET', :reason)
            """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("warehouseId", warehouseId)
                .addValue("accountId", accountId)
                .addValue("requestCode", requestCode)
                .addValue("reason", reason), keyHolder, new String[]{"ma_de_nghi"});
        Number key = keyHolder.getKey();
        if (key == null) throw new IllegalStateException("Không lấy được mã phiếu đề nghị vừa tạo.");
        return key.longValue();
    }

    public void insertRequestItems(long requestId, List<Long> productIds,
                                   List<BigDecimal> quantities, List<String> notes) {
        String sql = """
            INSERT INTO ct_de_nghi_nhap
                (ma_de_nghi, ma_san_pham, so_luong_de_nghi, ghi_chu)
            VALUES (:requestId, :productId, :quantity, :note)
            """;
        SqlParameterSource[] batch = new SqlParameterSource[productIds.size()];
        for (int i = 0; i < productIds.size(); i++) {
            batch[i] = new MapSqlParameterSource()
                    .addValue("requestId", requestId)
                    .addValue("productId", productIds.get(i))
                    .addValue("quantity", quantities.get(i))
                    .addValue("note", notes == null || i >= notes.size() ? null : notes.get(i));
        }
        jdbc.batchUpdate(sql, batch);
    }
}
