
package com.nhom6conga.foodchain.modules.chain.repository;

import com.nhom6conga.foodchain.modules.chain.dto.ChainPromotionForm;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class ChainPromotionRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public ChainPromotionRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Tham số phạm vi quản lý dùng chung
    private MapSqlParameterSource scopeParams(boolean all, List<Long> areas) {
        return new MapSqlParameterSource()
                .addValue("xemToanChuoi", all)
                .addValue("maKhuVucList",
                        areas == null || areas.isEmpty()
                                ? List.of(-1L)
                                : areas);
    }

    // ==================== DANH SÁCH KHUYẾN MÃI ====================

    public List<Map<String, Object>> findPromotions(
            boolean all,
            List<Long> areas) {

        String sql = """
            SELECT
                km.ma_khuyen_mai AS maKhuyenMaiId,
                km.ma_khuyen_mai_code AS maKhuyenMai,
                km.ten_khuyen_mai AS tenKhuyenMai,
                km.loai_giam AS loaiGiam,
                km.gia_tri_giam AS giaTriGiam,
                km.don_toi_thieu AS donToiThieu,
                km.ngan_sach AS nganSach,
                DATE_FORMAT(km.bat_dau, '%d/%m/%Y %H:%i') AS batDau,
                DATE_FORMAT(km.ket_thuc, '%d/%m/%Y %H:%i') AS ketThuc,
                km.trang_thai AS trangThai,
                tk.ten_dang_nhap AS nguoiTao,
                COUNT(DISTINCT CASE
                    WHEN :xemToanChuoi = TRUE OR EXISTS (
                        SELECT 1
                        FROM ton_kho t_count
                        JOIN kho k_count ON t_count.ma_kho = k_count.ma_kho
                        JOIN cua_hang ch_count ON k_count.ma_cua_hang = ch_count.ma_cua_hang
                        WHERE t_count.ma_san_pham = ks.ma_san_pham
                          AND ch_count.ma_khu_vuc IN (:maKhuVucList)
                    ) THEN ks.ma_san_pham
                END) AS soSanPham
            FROM chuong_trinh_khuyen_mai km
            JOIN tai_khoan tk
                ON km.nguoi_tao = tk.ma_tai_khoan
            LEFT JOIN km_san_pham ks
                ON km.ma_khuyen_mai = ks.ma_khuyen_mai
            WHERE (
                :xemToanChuoi = TRUE
                OR EXISTS (
                    SELECT 1
                    FROM km_san_pham ksp
                    JOIN ton_kho t
                        ON ksp.ma_san_pham = t.ma_san_pham
                    JOIN kho k
                        ON t.ma_kho = k.ma_kho
                    JOIN cua_hang ch
                        ON k.ma_cua_hang = ch.ma_cua_hang
                    WHERE ksp.ma_khuyen_mai = km.ma_khuyen_mai
                      AND ch.ma_khu_vuc IN (:maKhuVucList)
                )
            )
            GROUP BY
                km.ma_khuyen_mai,
                km.ma_khuyen_mai_code,
                km.ten_khuyen_mai,
                km.loai_giam,
                km.gia_tri_giam,
                km.don_toi_thieu,
                km.ngan_sach,
                km.bat_dau,
                km.ket_thuc,
                km.trang_thai,
                tk.ten_dang_nhap
            ORDER BY km.bat_dau DESC
            """;

        return jdbc.queryForList(sql, scopeParams(all, areas));
    }

    // ==================== SẢN PHẨM ÁP DỤNG ====================

    // Lấy danh sách sản phẩm đang kinh doanh theo phạm vi quản lý
    public List<Map<String, Object>> findActiveProducts(
            boolean all,
            List<Long> areas) {

        String sql = """
            SELECT sp.ma_san_pham AS maSanPham,
                   sp.ma_san_pham_code AS maSanPhamCode,
                   sp.ten_san_pham AS tenSanPham,
                   sp.gia_ban AS giaBan
            FROM san_pham sp
            WHERE sp.trang_thai = 'DANG_KINH_DOANH'
              AND (
                  :xemToanChuoi = TRUE
                  OR EXISTS (
                      SELECT 1
                      FROM ton_kho t
                      JOIN kho k ON t.ma_kho = k.ma_kho
                      JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
                      WHERE t.ma_san_pham = sp.ma_san_pham
                        AND ch.ma_khu_vuc IN (:maKhuVucList)
                  )
              )
            ORDER BY sp.ten_san_pham
            """;

        return jdbc.queryForList(sql, scopeParams(all, areas));
    }

    // Đếm số sản phẩm hợp lệ trong phạm vi quản lý
    public long countActiveProducts(
            List<Long> productIds,
            boolean all,
            List<Long> areas) {

        if (productIds == null || productIds.isEmpty()) {
            return 0;
        }

        String sql = """
            SELECT COUNT(DISTINCT sp.ma_san_pham)
            FROM san_pham sp
            WHERE sp.trang_thai = 'DANG_KINH_DOANH'
              AND sp.ma_san_pham IN (:ids)
              AND (
                  :xemToanChuoi = TRUE
                  OR EXISTS (
                      SELECT 1
                      FROM ton_kho t
                      JOIN kho k ON t.ma_kho = k.ma_kho
                      JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
                      WHERE t.ma_san_pham = sp.ma_san_pham
                        AND ch.ma_khu_vuc IN (:maKhuVucList)
                  )
              )
            """;

        MapSqlParameterSource params = scopeParams(all, areas)
                .addValue("ids", productIds.stream().distinct().toList());

        Long count = jdbc.queryForObject(sql, params, Long.class);

        return count == null ? 0 : count;
    }

    // Lấy danh sách sản phẩm thuộc chương trình khuyến mãi
    public List<Map<String, Object>> findPromotionProducts(
            long promotionId,
            boolean all,
            List<Long> areas) {

        String sql = """
            SELECT
                sp.ma_san_pham AS maSanPham,
                sp.ma_san_pham_code AS maSanPhamCode,
                sp.ten_san_pham AS tenSanPham,
                sp.gia_ban AS giaBan
            FROM km_san_pham ks
            JOIN san_pham sp
                ON ks.ma_san_pham = sp.ma_san_pham
            WHERE ks.ma_khuyen_mai = :promotionId
              AND (
                  :xemToanChuoi = TRUE
                  OR EXISTS (
                      SELECT 1
                      FROM ton_kho t
                      JOIN kho k
                          ON t.ma_kho = k.ma_kho
                      JOIN cua_hang ch
                          ON k.ma_cua_hang = ch.ma_cua_hang
                      WHERE t.ma_san_pham = sp.ma_san_pham
                        AND ch.ma_khu_vuc IN (:maKhuVucList)
                  )
              )
            ORDER BY sp.ten_san_pham
            """;

        MapSqlParameterSource params = scopeParams(all, areas)
                .addValue("promotionId", promotionId);

        return jdbc.queryForList(sql, params);
    }

    // ==================== TẠO KHUYẾN MÃI ====================

    // Kiểm tra mã khuyến mãi đã tồn tại chưa
    public boolean promotionCodeExists(String code) {

        Integer count = jdbc.queryForObject(
                """
                SELECT COUNT(*)
                FROM chuong_trinh_khuyen_mai
                WHERE ma_khuyen_mai_code = :code
                """,
                Map.of("code", code),
                Integer.class
        );

        return count != null && count > 0;
    }

    // Thêm chương trình khuyến mãi
    public long insertPromotion(
            ChainPromotionForm form,
            long accountId,
            String status) {

        String sql = """
            INSERT INTO chuong_trinh_khuyen_mai
                (ma_khuyen_mai_code, ten_khuyen_mai, mo_ta, loai_giam,
                 gia_tri_giam, giam_toi_da, ngan_sach, don_toi_thieu,
                 bat_dau, ket_thuc, nguoi_tao, trang_thai)
            VALUES
                (:code, :name, :description, :discountType,
                 :discountValue, :maxDiscount, :budget, :minimumOrder,
                 :startAt, :endAt, :creator, :status)
            """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("code", form.getMaKhuyenMaiCode().trim().toUpperCase())
                .addValue("name", form.getTenKhuyenMai().trim())
                .addValue("description", blankToNull(form.getMoTa()))
                .addValue("discountType", form.getLoaiGiam())
                .addValue("discountValue", form.getGiaTriGiam())
                .addValue("maxDiscount", form.getGiamToiDa())
                .addValue("budget", form.getNganSach())
                .addValue("minimumOrder", form.getDonToiThieu())
                .addValue("startAt", form.getBatDau())
                .addValue("endAt", form.getKetThuc())
                .addValue("creator", accountId)
                .addValue("status", status);

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(sql, params, keyHolder, new String[]{"ma_khuyen_mai"});

        Number key = keyHolder.getKey();

        if (key == null) {
            throw new IllegalStateException(
                    "Không lấy được mã chương trình vừa tạo."
            );
        }

        return key.longValue();
    }

    // Gắn sản phẩm vào chương trình khuyến mãi
    public void insertPromotionProducts(
            long promotionId,
            List<Long> productIds) {

        if (productIds == null || productIds.isEmpty()) {
            return;
        }

        String sql = """
            INSERT INTO km_san_pham
                (ma_khuyen_mai, ma_san_pham)
            VALUES
                (:promotionId, :productId)
            """;

        jdbc.batchUpdate(
                sql,
                productIds.stream()
                        .distinct()
                        .map(id -> new MapSqlParameterSource()
                                .addValue("promotionId", promotionId)
                                .addValue("productId", id))
                        .toArray(MapSqlParameterSource[]::new)
        );
    }

    // ==================== CHI TIẾT KHUYẾN MÃI ====================

    // Lấy thông tin chi tiết chương trình khuyến mãi
    public Map<String, Object> findPromotionDetail(
            long promotionId,
            boolean all,
            List<Long> areas) {

        String sql = """
        SELECT
            km.ma_khuyen_mai AS maKhuyenMaiId,
            km.ma_khuyen_mai_code AS maKhuyenMai,
                km.ten_khuyen_mai AS tenKhuyenMai,
                km.mo_ta AS moTa,
                km.loai_giam AS loaiGiam,
                km.gia_tri_giam AS giaTriGiam,
                km.giam_toi_da AS giamToiDa,
                km.ngan_sach AS nganSach,
                km.don_toi_thieu AS donToiThieu,
                DATE_FORMAT(km.bat_dau, '%d/%m/%Y %H:%i') AS batDau,
                DATE_FORMAT(km.ket_thuc, '%d/%m/%Y %H:%i') AS ketThuc,
                km.trang_thai AS trangThai,
                tk.ten_dang_nhap AS nguoiTao
            FROM chuong_trinh_khuyen_mai km
            JOIN tai_khoan tk
                ON km.nguoi_tao = tk.ma_tai_khoan
            WHERE km.ma_khuyen_mai = :promotionId
              AND (
                  :xemToanChuoi = TRUE
                  OR EXISTS (
                      SELECT 1
                      FROM km_san_pham ks
                      JOIN ton_kho t
                          ON ks.ma_san_pham = t.ma_san_pham
                      JOIN kho k
                          ON t.ma_kho = k.ma_kho
                      JOIN cua_hang ch
                          ON k.ma_cua_hang = ch.ma_cua_hang
                      WHERE ks.ma_khuyen_mai = km.ma_khuyen_mai
                        AND ch.ma_khu_vuc IN (:maKhuVucList)
                  )
              )
            """;

        List<Map<String, Object>> rows = jdbc.queryForList(
                sql,
                scopeParams(all, areas).addValue("promotionId", promotionId)
        );

        return rows.isEmpty() ? null : rows.get(0);
    }

    // ==================== TÀI KHOẢN ====================

    // Lấy mã tài khoản của người tạo
    public Long findAccountId(String username) {

        return jdbc.query(
                """
                SELECT ma_tai_khoan
                FROM tai_khoan
                WHERE ten_dang_nhap = :username
                  AND trang_thai = 'HOAT_DONG'
                """,
                Map.of("username", username),
                rs -> rs.next() ? rs.getLong(1) : null
        );
    }

    // ==================== HÀM HỖ TRỢ ====================

    private String blankToNull(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
    // Tự động cập nhật trạng thái khuyến mãi theo thời gian
public void updatePromotionStatuses() {

    // Chương trình đã hết hạn
    jdbc.update("""
        UPDATE chuong_trinh_khuyen_mai
        SET trang_thai = 'KET_THUC'
        WHERE trang_thai IN ('DA_DUYET', 'DANG_AP_DUNG')
          AND ket_thuc <= NOW()
        """, new MapSqlParameterSource());

    // Chương trình đã được duyệt và đến ngày bắt đầu
    jdbc.update("""
        UPDATE chuong_trinh_khuyen_mai
        SET trang_thai = 'DANG_AP_DUNG'
        WHERE trang_thai = 'DA_DUYET'
          AND bat_dau <= NOW()
          AND ket_thuc > NOW()
        """, new MapSqlParameterSource());
}

    // Lấy dữ liệu gốc phục vụ chỉnh sửa; truy vấn vẫn giới hạn theo phạm vi.
    public Map<String, Object> findPromotionForEdit(long promotionId, boolean all, List<Long> areas) {
        String sql = """
            SELECT km.ma_khuyen_mai AS maKhuyenMaiId,
                   km.ma_khuyen_mai_code AS maKhuyenMaiCode,
                   km.ten_khuyen_mai AS tenKhuyenMai,
                   km.mo_ta AS moTa,
                   km.loai_giam AS loaiGiam,
                   km.gia_tri_giam AS giaTriGiam,
                   km.giam_toi_da AS giamToiDa,
                   km.ngan_sach AS nganSach,
                   km.don_toi_thieu AS donToiThieu,
                   km.bat_dau AS batDauRaw,
                   km.ket_thuc AS ketThucRaw,
                   km.trang_thai AS trangThai
            FROM chuong_trinh_khuyen_mai km
            WHERE km.ma_khuyen_mai = :promotionId
              AND ( :xemToanChuoi = TRUE OR EXISTS (
                    SELECT 1 FROM km_san_pham ks
                    JOIN ton_kho t ON ks.ma_san_pham = t.ma_san_pham
                    JOIN kho k ON t.ma_kho = k.ma_kho
                    JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
                    WHERE ks.ma_khuyen_mai = km.ma_khuyen_mai
                      AND ch.ma_khu_vuc IN (:maKhuVucList)
              ))
            """;
        List<Map<String, Object>> rows = jdbc.queryForList(
                sql, scopeParams(all, areas).addValue("promotionId", promotionId));
        return rows.isEmpty() ? null : rows.get(0);
    }

    public List<Long> findPromotionProductIds(long promotionId) {
        return jdbc.queryForList(
                "SELECT ma_san_pham FROM km_san_pham WHERE ma_khuyen_mai = :id",
                Map.of("id", promotionId), Long.class);
    }

    public int updatePromotion(long promotionId, ChainPromotionForm form, boolean all, List<Long> areas) {
        String sql = """
            UPDATE chuong_trinh_khuyen_mai km
            SET ten_khuyen_mai = :name,
                mo_ta = :description,
                loai_giam = :discountType,
                gia_tri_giam = :discountValue,
                giam_toi_da = :maxDiscount,
                ngan_sach = :budget,
                don_toi_thieu = :minimumOrder,
                bat_dau = :startAt,
                ket_thuc = :endAt
            WHERE km.ma_khuyen_mai = :id
              AND km.trang_thai IN ('NHAP', 'TU_CHOI')
              AND ( :xemToanChuoi = TRUE OR EXISTS (
                    SELECT 1 FROM km_san_pham ks
                    JOIN ton_kho t ON ks.ma_san_pham = t.ma_san_pham
                    JOIN kho k ON t.ma_kho = k.ma_kho
                    JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
                    WHERE ks.ma_khuyen_mai = km.ma_khuyen_mai
                      AND ch.ma_khu_vuc IN (:maKhuVucList)
              ))
            """;
        MapSqlParameterSource params = scopeParams(all, areas)
                .addValue("id", promotionId)
                .addValue("name", form.getTenKhuyenMai().trim())
                .addValue("description", blankToNull(form.getMoTa()))
                .addValue("discountType", form.getLoaiGiam())
                .addValue("discountValue", form.getGiaTriGiam())
                .addValue("maxDiscount", form.getGiamToiDa())
                .addValue("budget", form.getNganSach())
                .addValue("minimumOrder", form.getDonToiThieu())
                .addValue("startAt", form.getBatDau())
                .addValue("endAt", form.getKetThuc());
        return jdbc.update(sql, params);
    }

    public void replacePromotionProducts(long promotionId, List<Long> productIds) {
        jdbc.update("DELETE FROM km_san_pham WHERE ma_khuyen_mai = :id", Map.of("id", promotionId));
        insertPromotionProducts(promotionId, productIds);
    }

    public int submitPromotionAgain(long promotionId, boolean all, List<Long> areas) {
        String sql = """
            UPDATE chuong_trinh_khuyen_mai km
            SET km.trang_thai = 'CHO_DUYET', km.nguoi_duyet = NULL
            WHERE km.ma_khuyen_mai = :id
              AND km.trang_thai IN ('NHAP', 'TU_CHOI')
              AND ( :xemToanChuoi = TRUE OR EXISTS (
                    SELECT 1 FROM km_san_pham ks
                    JOIN ton_kho t ON ks.ma_san_pham = t.ma_san_pham
                    JOIN kho k ON t.ma_kho = k.ma_kho
                    JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
                    WHERE ks.ma_khuyen_mai = km.ma_khuyen_mai
                      AND ch.ma_khu_vuc IN (:maKhuVucList)
              ))
            """;
        return jdbc.update(sql, scopeParams(all, areas).addValue("id", promotionId));
    }

    public int cancelPromotion(long promotionId, boolean all, List<Long> areas) {
        String sql = """
            UPDATE chuong_trinh_khuyen_mai km
            SET km.trang_thai = 'HUY'
            WHERE km.ma_khuyen_mai = :id
              AND km.trang_thai IN ('NHAP', 'CHO_DUYET', 'TU_CHOI')
              AND ( :xemToanChuoi = TRUE OR EXISTS (
                    SELECT 1 FROM km_san_pham ks
                    JOIN ton_kho t ON ks.ma_san_pham = t.ma_san_pham
                    JOIN kho k ON t.ma_kho = k.ma_kho
                    JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
                    WHERE ks.ma_khuyen_mai = km.ma_khuyen_mai
                      AND ch.ma_khu_vuc IN (:maKhuVucList)
              ))
            """;
        return jdbc.update(sql, scopeParams(all, areas).addValue("id", promotionId));
    }

}
