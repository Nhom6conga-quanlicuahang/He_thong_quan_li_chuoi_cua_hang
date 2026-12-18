package com.nhom6conga.foodchain.modules.chain.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public class ChainPriceRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public ChainPriceRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private MapSqlParameterSource scopeParams(boolean all, List<Long> areaIds) {
        List<Long> safeAreaIds = (areaIds == null || areaIds.isEmpty())
                ? List.of(-1L)
                : areaIds;

        return new MapSqlParameterSource()
                .addValue("xemToanChuoi", all)
                .addValue("maKhuVucList", safeAreaIds);
    }

    /** Danh sách lịch sử/đề xuất giá trong phạm vi được phân quyền. */
    public List<Map<String, Object>> findPrices(
            boolean all,
            List<Long> areaIds,
            String keyword,
            String status,
            Long categoryId,
            String creator,
            LocalDateTime from,
            LocalDateTime to) {

        String sql = """
                SELECT
                    ls.ma_lich_su_gia AS maLichSuGia,
                    sp.ma_san_pham AS maSanPham,
                    sp.ma_san_pham_code AS maSanPhamCode,
                    sp.ten_san_pham AS tenSanPham,
                    dm.ten_danh_muc AS tenDanhMuc,
                    sp.gia_ban AS giaHienTai,
                    ls.gia_cu AS giaCu,
                    ls.gia_moi AS giaMoi,
                    ROUND((ls.gia_moi - ls.gia_cu) / NULLIF(ls.gia_cu, 0) * 100, 2)
                        AS phanTramThayDoi,
                    DATE_FORMAT(ls.hieu_luc_tu, '%d/%m/%Y %H:%i') AS hieuLucTu,
                    ls.hieu_luc_tu AS hieuLucRaw,
                    ls.ly_do AS lyDo,
                    ls.trang_thai AS trangThai,
                    tk.ten_dang_nhap AS nguoiTao,
                    COALESCE(duyet.ten_dang_nhap, '-') AS nguoiPheDuyet,
                    ls.tao_boi AS nguoiTaoId,
                    ls.phe_duyet_boi AS nguoiPheDuyetId,
                    DATE_FORMAT(ls.tao_luc, '%d/%m/%Y %H:%i') AS taoLuc,
                    CASE
                        WHEN ls.trang_thai = 'DA_DUYET' AND ls.hieu_luc_tu > NOW()
                            THEN 'SAP_HIEU_LUC'
                        WHEN ls.trang_thai = 'DA_DUYET' AND ls.hieu_luc_tu <= NOW()
                            THEN 'DA_HIEU_LUC'
                        ELSE ls.trang_thai
                    END AS tinhTrangHieuLuc
                FROM lich_su_gia_ban ls
                JOIN san_pham sp ON sp.ma_san_pham = ls.ma_san_pham
                JOIN danh_muc_san_pham dm ON dm.ma_danh_muc = sp.ma_danh_muc
                JOIN tai_khoan tk ON tk.ma_tai_khoan = ls.tao_boi
                LEFT JOIN tai_khoan duyet ON duyet.ma_tai_khoan = ls.phe_duyet_boi
                WHERE
                    (
                        :xemToanChuoi = TRUE
                        OR EXISTS (
                            SELECT 1
                            FROM ton_kho t
                            JOIN kho k ON k.ma_kho = t.ma_kho
                            JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
                            WHERE t.ma_san_pham = sp.ma_san_pham
                              AND ch.ma_khu_vuc IN (:maKhuVucList)
                        )
                    )
                    AND (
                        :keyword = ''
                        OR sp.ma_san_pham_code LIKE CONCAT('%', :keyword, '%')
                        OR sp.ten_san_pham LIKE CONCAT('%', :keyword, '%')
                    )
                    AND (:status = '' OR ls.trang_thai = :status)
                    AND (:categoryId IS NULL OR sp.ma_danh_muc = :categoryId)
                    AND (:creator = '' OR tk.ten_dang_nhap LIKE CONCAT('%', :creator, '%'))
                    AND (:fromDate IS NULL OR ls.tao_luc >= :fromDate)
                    AND (:toDate IS NULL OR ls.tao_luc < :toDate)
                ORDER BY ls.tao_luc DESC, ls.ma_lich_su_gia DESC
                """;

        MapSqlParameterSource params = scopeParams(all, areaIds)
                .addValue("keyword", safe(keyword))
                .addValue("status", safe(status))
                .addValue("categoryId", categoryId)
                .addValue("creator", safe(creator))
                .addValue("fromDate", from)
                .addValue("toDate", to);

        return jdbc.queryForList(sql, params);
    }

    public List<Map<String, Object>> categories() {
        String sql = """
                SELECT ma_danh_muc AS maDanhMuc, ten_danh_muc AS tenDanhMuc
                FROM danh_muc_san_pham
                WHERE trang_thai = 'HOAT_DONG'
                ORDER BY ten_danh_muc
                """;
        return jdbc.queryForList(sql, new MapSqlParameterSource());
    }

    /** Danh sách sản phẩm có tồn kho trong phạm vi được giao. */
    public List<Map<String, Object>> products(boolean all, List<Long> areaIds) {
        String sql = """
                SELECT
                    sp.ma_san_pham AS maSanPham,
                    sp.ma_san_pham_code AS maSanPhamCode,
                    sp.ten_san_pham AS tenSanPham,
                    sp.gia_ban AS giaHienTai
                FROM san_pham sp
                WHERE sp.trang_thai = 'DANG_KINH_DOANH'
                  AND (
                      :xemToanChuoi = TRUE
                      OR EXISTS (
                          SELECT 1
                          FROM ton_kho t
                          JOIN kho k ON k.ma_kho = t.ma_kho
                          JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
                          WHERE t.ma_san_pham = sp.ma_san_pham
                            AND ch.ma_khu_vuc IN (:maKhuVucList)
                      )
                  )
                ORDER BY sp.ten_san_pham
                """;
        return jdbc.queryForList(sql, scopeParams(all, areaIds));
    }

    /** Đọc sản phẩm và khóa dòng sản phẩm để tránh hai yêu cầu đổi giá đồng thời. */
    public Map<String, Object> lockProduct(long productId, boolean all, List<Long> areaIds) {
        String sql = """
                SELECT sp.ma_san_pham AS maSanPham, sp.gia_ban AS giaHienTai
                FROM san_pham sp
                WHERE sp.ma_san_pham = :productId
                  AND sp.trang_thai = 'DANG_KINH_DOANH'
                  AND (
                      :xemToanChuoi = TRUE
                      OR EXISTS (
                          SELECT 1
                          FROM ton_kho t
                          JOIN kho k ON k.ma_kho = t.ma_kho
                          JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
                          WHERE t.ma_san_pham = sp.ma_san_pham
                            AND ch.ma_khu_vuc IN (:maKhuVucList)
                      )
                  )
                FOR UPDATE
                """;

        List<Map<String, Object>> rows = jdbc.queryForList(
                sql,
                scopeParams(all, areaIds).addValue("productId", productId));
        return rows.isEmpty() ? null : rows.get(0);
    }

    public Long accountId(String username) {
        List<Long> ids = jdbc.query(
                "SELECT ma_tai_khoan FROM tai_khoan WHERE ten_dang_nhap = :username AND trang_thai = 'HOAT_DONG'",
                new MapSqlParameterSource("username", username),
                (rs, rowNum) -> rs.getLong("ma_tai_khoan"));
        return ids.isEmpty() ? null : ids.get(0);
    }

    /** Một sản phẩm chỉ được có một thay đổi giá đang chờ hoặc đã duyệt nhưng chưa áp dụng. */
    public boolean hasOpenProposal(long productId) {
        Integer count = jdbc.queryForObject("""
                SELECT COUNT(*)
                FROM lich_su_gia_ban ls
                JOIN san_pham sp ON sp.ma_san_pham = ls.ma_san_pham
                WHERE ls.ma_san_pham = :productId
                  AND (
                      ls.trang_thai = 'CHO_DUYET'
                      OR (
                          ls.trang_thai = 'DA_DUYET'
                          AND (ls.hieu_luc_tu > NOW() OR sp.gia_ban = ls.gia_cu)
                      )
                  )
                """,
                new MapSqlParameterSource("productId", productId),
                Integer.class);
        return count != null && count > 0;
    }

    public int insertProposal(
            long productId,
            BigDecimal oldPrice,
            BigDecimal newPrice,
            LocalDateTime effectiveAt,
            String reason,
            long creatorId) {

        String sql = """
                INSERT INTO lich_su_gia_ban
                    (ma_san_pham, gia_cu, gia_moi, hieu_luc_tu, ly_do, tao_boi, trang_thai)
                VALUES
                    (:productId, :oldPrice, :newPrice, :effectiveAt, :reason, :creatorId, 'CHO_DUYET')
                """;

        return jdbc.update(sql, new MapSqlParameterSource()
                .addValue("productId", productId)
                .addValue("oldPrice", oldPrice)
                .addValue("newPrice", newPrice)
                .addValue("effectiveAt", effectiveAt)
                .addValue("reason", reason)
                .addValue("creatorId", creatorId));
    }

    /** Lấy và khóa đề xuất trước khi duyệt/từ chối. */
    public Map<String, Object> proposalForAction(long proposalId, boolean all, List<Long> areaIds) {
        String sql = """
                SELECT
                    ls.ma_lich_su_gia AS maLichSuGia,
                    ls.ma_san_pham AS maSanPham,
                    ls.gia_cu AS giaCu,
                    ls.tao_boi AS nguoiTaoId,
                    ls.trang_thai AS trangThai
                FROM lich_su_gia_ban ls
                JOIN san_pham sp ON sp.ma_san_pham = ls.ma_san_pham
                WHERE ls.ma_lich_su_gia = :proposalId
                  AND (
                      :xemToanChuoi = TRUE
                      OR EXISTS (
                          SELECT 1
                          FROM ton_kho t
                          JOIN kho k ON k.ma_kho = t.ma_kho
                          JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
                          WHERE t.ma_san_pham = sp.ma_san_pham
                            AND ch.ma_khu_vuc IN (:maKhuVucList)
                      )
                  )
                FOR UPDATE
                """;

        List<Map<String, Object>> rows = jdbc.queryForList(
                sql,
                scopeParams(all, areaIds).addValue("proposalId", proposalId));
        return rows.isEmpty() ? null : rows.get(0);
    }

    public int updateStatus(long proposalId, long approverId, String status) {
        return jdbc.update("""
                UPDATE lich_su_gia_ban
                SET trang_thai = :status, phe_duyet_boi = :approverId
                WHERE ma_lich_su_gia = :proposalId
                  AND trang_thai = 'CHO_DUYET'
                """,
                new MapSqlParameterSource()
                        .addValue("proposalId", proposalId)
                        .addValue("approverId", approverId)
                        .addValue("status", status));
    }

    /** Áp dụng các mức giá đã duyệt và đã đến thời điểm hiệu lực. */
    public int applyDueApprovedPrices() {
        List<Map<String, Object>> dueRows = jdbc.queryForList("""
                SELECT
                    ls.ma_lich_su_gia AS maLichSuGia,
                    ls.ma_san_pham AS maSanPham,
                    ls.gia_cu AS giaCu,
                    ls.gia_moi AS giaMoi
                FROM lich_su_gia_ban ls
                JOIN san_pham sp ON sp.ma_san_pham = ls.ma_san_pham
                WHERE ls.trang_thai = 'DA_DUYET'
                  AND ls.hieu_luc_tu <= NOW()
                  AND sp.gia_ban = ls.gia_cu
                ORDER BY ls.hieu_luc_tu, ls.ma_lich_su_gia
                FOR UPDATE
                """, new MapSqlParameterSource());

        int applied = 0;
        for (Map<String, Object> row : dueRows) {
            int updated = jdbc.update("""
                    UPDATE san_pham
                    SET gia_ban = :newPrice
                    WHERE ma_san_pham = :productId
                      AND gia_ban = :oldPrice
                    """,
                    new MapSqlParameterSource()
                            .addValue("productId", row.get("maSanPham"))
                            .addValue("oldPrice", row.get("giaCu"))
                            .addValue("newPrice", row.get("giaMoi")));
            applied += updated;
        }
        return applied;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
