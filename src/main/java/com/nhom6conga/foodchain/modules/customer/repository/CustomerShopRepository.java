package com.nhom6conga.foodchain.modules.customer.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Repository
public class CustomerShopRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public CustomerShopRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record StoreOption(Long id, String code, String name, String address, String phone) {}

    public record CategorySummary(Long id, String code, String name, String description, long productCount) {}

    public record ProductCard(Long id, String code, String name, String description,
                              Long categoryId, String categoryName, String unit,
                              BigDecimal price, BigDecimal stock, BigDecimal minStock,
                              Boolean trackExpiry) {
        /** Product photography is keyed by the catalogue code so every seeded row gets its own matching image. */
        public String getImageUrl() {
            return switch (code == null ? "" : code) {
                case "SP001" -> photo("1751200365135-9e9eb01a2919"); // leafy greens
                case "SP002" -> photo("1447175008436-054170c2e979"); // carrots
                case "SP003" -> photo("1774351922689-896a9340aa7b"); // potatoes
                case "SP004" -> photo("1603048297172-c92544798d5a"); // pork
                case "SP005" -> photo("1607623814075-e51df1bdc82f"); // beef
                case "SP006" -> photo("1772472023164-61a6f0da9200"); // eggs
                case "SP007" -> photo("1746964245994-b1d15d7df515"); // fish
                case "SP008" -> photo("1565680018434-b513d5e5fd47"); // shrimp
                case "SP009" -> photo("1550583724-b2692b85b150"); // milk
                case "SP010" -> photo("1488477181946-6428a0291777"); // yogurt
                case "SP011" -> photo("1602143407151-7111542de6e8"); // bottled water
                case "SP012" -> photo("1750085037147-0f141272a67f"); // soft drink shelf
                case "SP013" -> photo("1788519036479-4745805551e2"); // packaged instant noodles
                case "SP014" -> photo("1704916029292-ec7b5976204c"); // rice
                case "SP015" -> "https://arbrafoods.com.br/assets/feijao_mung-CkMhBYja.jpg"; // dried mung beans
                case "SP016" -> "https://s3-hcmc02.higiocloud.vn/images/2023/06/nuoc-mam-nam-ngu-10-do-dam-chai-900ml-202304131727238371-20230612023333.jpg"; // Vietnamese fish sauce
                case "SP017" -> photo("1641679103706-fc8542e2a97a"); // white sugar
                case "SP018" -> photo("1688895061981-4f7b10d4e4da"); // real sausages
                case "SP019" -> photo("1513519683267-4ee6761728ac"); // butter cookies
                case "SP020" -> photo("1640665537144-332e34442f85"); // canned tomatoes
                default -> null;
            };
        }

        private static String photo(String id) {
            return "https://images.unsplash.com/photo-" + id + "?auto=format&fit=crop&w=900&q=82";
        }
    }

    public record StockRow(Long lotId, BigDecimal quantity, LocalDate expiry) {}

    public record OrderContext(Long shiftId, Long employeeId) {}

    public List<StoreOption> activeStores() {
        return jdbc.query("""
                SELECT ch.ma_cua_hang, ch.ma_cua_hang_code, ch.ten_cua_hang, ch.dia_chi, ch.so_dien_thoai
                FROM cua_hang ch
                JOIN kho k ON k.ma_cua_hang = ch.ma_cua_hang AND k.trang_thai = 'HOAT_DONG'
                WHERE ch.trang_thai = 'HOAT_DONG'
                ORDER BY ch.ma_cua_hang ASC
                """, Collections.emptyMap(), (rs, i) -> new StoreOption(
                rs.getLong("ma_cua_hang"),
                rs.getString("ma_cua_hang_code"),
                rs.getString("ten_cua_hang"),
                rs.getString("dia_chi"),
                rs.getString("so_dien_thoai")));
    }

    public List<CategorySummary> activeCategories() {
        return jdbc.query("""
                SELECT dm.ma_danh_muc, dm.ma_danh_muc_code, dm.ten_danh_muc, dm.mo_ta,
                       COUNT(sp.ma_san_pham) AS product_count
                FROM danh_muc_san_pham dm
                LEFT JOIN san_pham sp ON sp.ma_danh_muc = dm.ma_danh_muc AND sp.trang_thai = 'DANG_KINH_DOANH'
                WHERE dm.trang_thai = 'HOAT_DONG'
                GROUP BY dm.ma_danh_muc, dm.ma_danh_muc_code, dm.ten_danh_muc, dm.mo_ta
                ORDER BY dm.ten_danh_muc ASC
                """, Collections.emptyMap(), (rs, i) -> new CategorySummary(
                rs.getLong("ma_danh_muc"),
                rs.getString("ma_danh_muc_code"),
                rs.getString("ten_danh_muc"),
                rs.getString("mo_ta"),
                rs.getLong("product_count")));
    }

    public List<ProductCard> catalog(Long storeId, Long categoryId, String keyword, String sort) {
        String orderBy = switch (sort == null ? "" : sort) {
            case "price_asc" -> "sp.gia_ban ASC, sp.ten_san_pham ASC";
            case "price_desc" -> "sp.gia_ban DESC, sp.ten_san_pham ASC";
            case "stock_desc" -> "ton DESC, sp.ten_san_pham ASC";
            default -> "CASE WHEN ton > 0 THEN 0 ELSE 1 END, sp.ten_san_pham ASC";
        };
        String sql = """
                SELECT sp.ma_san_pham, sp.ma_san_pham_code, sp.ten_san_pham, sp.mo_ta,
                       dm.ma_danh_muc, dm.ten_danh_muc, dvt.ten_don_vi, sp.gia_ban,
                       sp.muc_ton_toi_thieu, sp.theo_doi_han_su_dung,
                       COALESCE(SUM(CASE WHEN k.ma_kho IS NOT NULL
                                              AND (tk.ma_lo_hang IS NULL OR lh.han_su_dung IS NULL OR lh.han_su_dung >= CURRENT_DATE())
                                         THEN tk.so_luong ELSE 0 END), 0) AS ton
                FROM san_pham sp
                JOIN danh_muc_san_pham dm ON dm.ma_danh_muc = sp.ma_danh_muc
                JOIN don_vi_tinh dvt ON dvt.ma_don_vi = sp.ma_don_vi
                LEFT JOIN kho k ON k.trang_thai = 'HOAT_DONG' AND (:storeId IS NULL OR k.ma_cua_hang = :storeId)
                LEFT JOIN ton_kho tk ON tk.ma_kho = k.ma_kho AND tk.ma_san_pham = sp.ma_san_pham
                LEFT JOIN lo_hang lh ON lh.ma_lo_hang = tk.ma_lo_hang
                WHERE sp.trang_thai = 'DANG_KINH_DOANH'
                  AND (:categoryId IS NULL OR sp.ma_danh_muc = :categoryId)
                  AND (:kw IS NULL OR sp.ten_san_pham LIKE :pattern OR sp.ma_san_pham_code LIKE :pattern)
                GROUP BY sp.ma_san_pham, sp.ma_san_pham_code, sp.ten_san_pham, sp.mo_ta,
                         dm.ma_danh_muc, dm.ten_danh_muc, dvt.ten_don_vi, sp.gia_ban,
                         sp.muc_ton_toi_thieu, sp.theo_doi_han_su_dung
                ORDER BY\s""" + orderBy;

        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        var params = new MapSqlParameterSource()
                .addValue("storeId", storeId)
                .addValue("categoryId", categoryId)
                .addValue("kw", kw)
                .addValue("pattern", kw == null ? "%" : "%" + kw + "%");
        return jdbc.query(sql, params, (rs, i) -> new ProductCard(
                rs.getLong("ma_san_pham"),
                rs.getString("ma_san_pham_code"),
                rs.getString("ten_san_pham"),
                rs.getString("mo_ta"),
                rs.getLong("ma_danh_muc"),
                rs.getString("ten_danh_muc"),
                rs.getString("ten_don_vi"),
                rs.getBigDecimal("gia_ban"),
                rs.getBigDecimal("ton"),
                rs.getBigDecimal("muc_ton_toi_thieu"),
                rs.getBoolean("theo_doi_han_su_dung")));
    }

    public ProductCard productDetail(Long productId, Long storeId) {
        List<ProductCard> rows = jdbc.query("""
                SELECT sp.ma_san_pham, sp.ma_san_pham_code, sp.ten_san_pham, sp.mo_ta,
                       dm.ma_danh_muc, dm.ten_danh_muc, dvt.ten_don_vi, sp.gia_ban,
                       sp.muc_ton_toi_thieu, sp.theo_doi_han_su_dung,
                       COALESCE(SUM(CASE WHEN k.ma_kho IS NOT NULL
                                              AND (tk.ma_lo_hang IS NULL OR lh.han_su_dung IS NULL OR lh.han_su_dung >= CURRENT_DATE())
                                         THEN tk.so_luong ELSE 0 END), 0) AS ton
                FROM san_pham sp
                JOIN danh_muc_san_pham dm ON dm.ma_danh_muc = sp.ma_danh_muc
                JOIN don_vi_tinh dvt ON dvt.ma_don_vi = sp.ma_don_vi
                LEFT JOIN kho k ON k.trang_thai = 'HOAT_DONG' AND (:storeId IS NULL OR k.ma_cua_hang = :storeId)
                LEFT JOIN ton_kho tk ON tk.ma_kho = k.ma_kho AND tk.ma_san_pham = sp.ma_san_pham
                LEFT JOIN lo_hang lh ON lh.ma_lo_hang = tk.ma_lo_hang
                WHERE sp.ma_san_pham = :productId AND sp.trang_thai = 'DANG_KINH_DOANH'
                GROUP BY sp.ma_san_pham, sp.ma_san_pham_code, sp.ten_san_pham, sp.mo_ta,
                         dm.ma_danh_muc, dm.ten_danh_muc, dvt.ten_don_vi, sp.gia_ban,
                         sp.muc_ton_toi_thieu, sp.theo_doi_han_su_dung
                """, new MapSqlParameterSource().addValue("productId", productId).addValue("storeId", storeId),
                (rs, i) -> new ProductCard(
                        rs.getLong("ma_san_pham"),
                        rs.getString("ma_san_pham_code"),
                        rs.getString("ten_san_pham"),
                        rs.getString("mo_ta"),
                        rs.getLong("ma_danh_muc"),
                        rs.getString("ten_danh_muc"),
                        rs.getString("ten_don_vi"),
                        rs.getBigDecimal("gia_ban"),
                        rs.getBigDecimal("ton"),
                        rs.getBigDecimal("muc_ton_toi_thieu"),
                        rs.getBoolean("theo_doi_han_su_dung")));
        return rows.isEmpty() ? null : rows.getFirst();
    }

    public List<Map<String, Object>> storeStockBreakdown(Long productId) {
        return jdbc.queryForList("""
                SELECT ch.ma_cua_hang AS storeId,
                       ch.ten_cua_hang AS storeName,
                       ch.dia_chi AS address,
                       COALESCE(SUM(CASE WHEN tk.ma_lo_hang IS NULL OR lh.han_su_dung IS NULL OR lh.han_su_dung >= CURRENT_DATE()
                                         THEN tk.so_luong ELSE 0 END), 0) AS stock
                FROM cua_hang ch
                JOIN kho k ON k.ma_cua_hang = ch.ma_cua_hang AND k.trang_thai = 'HOAT_DONG'
                LEFT JOIN ton_kho tk ON tk.ma_kho = k.ma_kho AND tk.ma_san_pham = :productId
                LEFT JOIN lo_hang lh ON lh.ma_lo_hang = tk.ma_lo_hang
                WHERE ch.trang_thai = 'HOAT_DONG'
                GROUP BY ch.ma_cua_hang, ch.ten_cua_hang, ch.dia_chi
                ORDER BY stock DESC, ch.ten_cua_hang ASC
                """, Map.of("productId", productId));
    }

    public List<Map<String, Object>> productReviews(Long productId) {
        return jdbc.queryForList("""
                SELECT dg.so_sao AS rating, dg.tieu_de AS title, dg.noi_dung AS comment,
                       dg.tao_luc AS createdAt, COALESCE(kh.ho_ten, 'Khách hàng') AS customerName
                FROM danh_gia_san_pham dg
                LEFT JOIN khach_hang kh ON kh.ma_khach_hang = dg.ma_khach_hang
                WHERE dg.ma_san_pham = :productId AND dg.trang_thai = 'HIEN_THI'
                ORDER BY dg.tao_luc DESC
                LIMIT 6
                """, Map.of("productId", productId));
    }

    public List<StockRow> lockStock(Long storeId, Long productId) {
        return jdbc.query("""
                SELECT tk.ma_lo_hang, tk.so_luong, lh.han_su_dung
                FROM ton_kho tk
                JOIN kho k ON k.ma_kho = tk.ma_kho AND k.trang_thai = 'HOAT_DONG'
                LEFT JOIN lo_hang lh ON lh.ma_lo_hang = tk.ma_lo_hang
                WHERE k.ma_cua_hang = :storeId AND tk.ma_san_pham = :productId AND tk.so_luong > 0
                  AND (lh.han_su_dung IS NULL OR lh.han_su_dung >= CURRENT_DATE())
                ORDER BY lh.han_su_dung IS NULL, lh.han_su_dung, tk.ma_ton_kho
                FOR UPDATE
                """, Map.of("storeId", storeId, "productId", productId), (rs, i) -> {
            long lot = rs.getLong("ma_lo_hang");
            Long lotId = rs.wasNull() ? null : lot;
            Date expiry = rs.getDate("han_su_dung");
            return new StockRow(lotId, rs.getBigDecimal("so_luong"), expiry == null ? null : expiry.toLocalDate());
        });
    }

    public OrderContext resolveOrderContext(Long storeId) {
        List<OrderContext> rows = jdbc.query("""
                SELECT ca.ma_ca_lam, ca.ma_nhan_vien
                FROM ca_lam_thuc_te ca
                JOIN nhan_vien nv ON nv.ma_nhan_vien = ca.ma_nhan_vien
                WHERE nv.ma_cua_hang = :storeId
                ORDER BY CASE WHEN ca.trang_thai = 'DANG_MO' THEN 0 ELSE 1 END, ca.ma_ca_lam DESC
                LIMIT 1
                """, Map.of("storeId", storeId), (rs, i) -> new OrderContext(rs.getLong("ma_ca_lam"), rs.getLong("ma_nhan_vien")));
        if (!rows.isEmpty()) {
            return rows.getFirst();
        }
        List<OrderContext> fallback = jdbc.query("""
                SELECT ca.ma_ca_lam, ca.ma_nhan_vien
                FROM ca_lam_thuc_te ca
                ORDER BY ca.ma_ca_lam DESC
                LIMIT 1
                """, Collections.emptyMap(), (rs, i) -> new OrderContext(rs.getLong("ma_ca_lam"), rs.getLong("ma_nhan_vien")));
        if (fallback.isEmpty()) {
            throw new IllegalStateException("Hệ thống chưa có ca làm mở để tiếp nhận đơn hàng.");
        }
        return fallback.getFirst();
    }

    public Map<String, Object> findUsableVoucher(Long voucherKhId, Long customerId) {
        if (voucherKhId == null || customerId == null) return null;
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT vkh.ma_voucher_kh AS voucherKhId,
                       v.ma_voucher_code AS code,
                       v.ten_voucher AS name,
                       v.loai_giam AS discountType,
                       v.gia_tri_giam AS discountValue,
                       v.gia_tri_don_toi_thieu AS minOrder,
                       v.giam_toi_da AS maxDiscount
                FROM voucher_khach_hang vkh
                JOIN voucher v ON v.ma_voucher = vkh.ma_voucher
                WHERE vkh.ma_voucher_kh = :voucherKhId
                  AND vkh.ma_khach_hang = :customerId
                  AND vkh.trang_thai = 'CHUA_DUNG'
                  AND v.trang_thai = 'HOAT_DONG'
                  AND CURRENT_DATE() BETWEEN v.ngay_bat_dau AND v.ngay_het_han
                """, Map.of("voucherKhId", voucherKhId, "customerId", customerId));
        return rows.isEmpty() ? null : rows.getFirst();
    }

    public List<Map<String, Object>> usableVouchers(Long customerId) {
        if (customerId == null) return List.of();
        return jdbc.queryForList("""
                SELECT vkh.ma_voucher_kh AS voucherKhId,
                       v.ma_voucher_code AS code,
                       v.ten_voucher AS name,
                       v.loai_giam AS discountType,
                       v.gia_tri_giam AS discountValue,
                       v.gia_tri_don_toi_thieu AS minOrder,
                       v.giam_toi_da AS maxDiscount,
                       v.ngay_het_han AS expiresAt
                FROM voucher_khach_hang vkh
                JOIN voucher v ON v.ma_voucher = vkh.ma_voucher
                WHERE vkh.ma_khach_hang = :customerId
                  AND vkh.trang_thai = 'CHUA_DUNG'
                  AND v.trang_thai = 'HOAT_DONG'
                  AND CURRENT_DATE() BETWEEN v.ngay_bat_dau AND v.ngay_het_han
                ORDER BY v.ngay_het_han ASC
                """, Map.of("customerId", customerId));
    }

    public long createOrder(Long storeId, OrderContext ctx, Long customerId,
                            String invoiceCode, BigDecimal subtotal, BigDecimal discount,
                            BigDecimal total, String status, String note) {
        var params = new MapSqlParameterSource()
                .addValue("code", invoiceCode)
                .addValue("storeId", storeId)
                .addValue("shiftId", ctx.shiftId())
                .addValue("employeeId", ctx.employeeId())
                .addValue("customerId", customerId)
                .addValue("subtotal", subtotal)
                .addValue("discount", discount)
                .addValue("total", total)
                .addValue("status", status)
                .addValue("note", note);
        var key = new GeneratedKeyHolder();
        jdbc.update("""
                INSERT INTO hoa_don(ma_hoa_don_code, ma_cua_hang, ma_ca_lam, ma_nhan_vien, ma_khach_hang,
                    ngay_lap, tong_tien_hang, tien_giam, diem_su_dung, tong_thanh_toan, trang_thai, ghi_chu)
                VALUES(:code, :storeId, :shiftId, :employeeId, :customerId,
                    CURRENT_TIMESTAMP, :subtotal, :discount, 0, :total, :status, :note)
                """, params, key, new String[]{"ma_hoa_don"});
        return key.getKey().longValue();
    }

    public void addOrderLine(long invoiceId, ProductCard product, StockRow stock, BigDecimal qty, BigDecimal amount) {
        jdbc.update("""
                INSERT INTO ct_hoa_don(ma_hoa_don, ma_san_pham, ma_lo_hang, ten_san_pham_luc_ban,
                    don_vi_luc_ban, so_luong, don_gia, tien_giam, thanh_tien)
                VALUES(:invoiceId, :productId, :lotId, :name, :unit, :qty, :price, 0, :amount)
                """, new MapSqlParameterSource()
                .addValue("invoiceId", invoiceId)
                .addValue("productId", product.id())
                .addValue("lotId", stock.lotId())
                .addValue("name", product.name())
                .addValue("unit", product.unit())
                .addValue("qty", qty)
                .addValue("price", product.price())
                .addValue("amount", amount));
    }

    public void deductStock(Long storeId, Long productId, StockRow row, BigDecimal qty, String invoiceCode) {
        var p = new MapSqlParameterSource()
                .addValue("storeId", storeId)
                .addValue("productId", productId)
                .addValue("lotId", row.lotId())
                .addValue("qty", qty);
        int changed = jdbc.update("""
                UPDATE ton_kho tk
                JOIN kho k ON k.ma_kho = tk.ma_kho
                SET tk.so_luong = tk.so_luong - :qty
                WHERE k.ma_cua_hang = :storeId AND tk.ma_san_pham = :productId
                  AND ((:lotId IS NULL AND tk.ma_lo_hang IS NULL) OR tk.ma_lo_hang = :lotId)
                  AND tk.so_luong >= :qty
                """, p);
        if (changed == 0) {
            throw new IllegalArgumentException("Tồn kho sản phẩm vừa thay đổi, vui lòng kiểm tra lại giỏ hàng.");
        }
        BigDecimal after = jdbc.queryForObject("""
                SELECT tk.so_luong FROM ton_kho tk
                JOIN kho k ON k.ma_kho = tk.ma_kho
                WHERE k.ma_cua_hang = :storeId AND tk.ma_san_pham = :productId
                  AND ((:lotId IS NULL AND tk.ma_lo_hang IS NULL) OR tk.ma_lo_hang = :lotId)
                """, p, BigDecimal.class);
        jdbc.update("""
                INSERT INTO bien_dong_ton_kho(ma_kho, ma_san_pham, ma_lo_hang, loai_bien_dong,
                    so_luong_thay_doi, ton_sau, loai_chung_tu, ma_chung_tu)
                SELECT k.ma_kho, :productId, :lotId, 'BAN', :delta, :after, 'HOA_DON', :invoiceCode
                FROM kho k WHERE k.ma_cua_hang = :storeId AND k.trang_thai = 'HOAT_DONG'
                """, p.addValue("delta", qty.negate()).addValue("after", after).addValue("invoiceCode", invoiceCode));
    }

    public void recordPayment(long invoiceId, BigDecimal amount, String method, String status) {
        jdbc.update("""
                INSERT INTO thanh_toan(ma_hoa_don, phuong_thuc, so_tien, trang_thai, xac_nhan_luc)
                VALUES(:invoiceId, :method, :amount, :status,
                    CASE WHEN :status = 'DA_THANH_TOAN' THEN CURRENT_TIMESTAMP ELSE NULL END)
                """, new MapSqlParameterSource()
                .addValue("invoiceId", invoiceId)
                .addValue("method", method)
                .addValue("amount", amount)
                .addValue("status", status));
    }

    public void consumeVoucher(Long voucherKhId, long invoiceId) {
        jdbc.update("""
                UPDATE voucher_khach_hang SET trang_thai = 'DA_DUNG'
                WHERE ma_voucher_kh = :voucherKhId AND trang_thai = 'CHUA_DUNG'
                """, Map.of("voucherKhId", voucherKhId));
        jdbc.update("""
                INSERT INTO su_dung_voucher(ma_voucher_kh, ma_hoa_don)
                VALUES(:voucherKhId, :invoiceId)
                """, Map.of("voucherKhId", voucherKhId, "invoiceId", invoiceId));
    }

    public List<Map<String, Object>> customerOrders(Long customerId) {
        if (customerId == null) return List.of();
        return jdbc.queryForList("""
                SELECT hd.ma_hoa_don AS id,
                       hd.ma_hoa_don_code AS code,
                       DATE_FORMAT(hd.ngay_lap, '%d/%m/%Y %H:%i') AS createdAtText,
                       ch.ten_cua_hang AS storeName,
                       hd.tong_tien_hang AS subtotal,
                       hd.tien_giam AS discount,
                       hd.tong_thanh_toan AS total,
                       hd.trang_thai AS status,
                       hd.ghi_chu AS note,
                       (SELECT GROUP_CONCAT(CONCAT(ct.ten_san_pham_luc_ban, ' x', TRIM(TRAILING '.000' FROM CAST(ct.so_luong AS CHAR))) SEPARATOR ', ')
                        FROM ct_hoa_don ct WHERE ct.ma_hoa_don = hd.ma_hoa_don) AS itemsSummary
                FROM hoa_don hd
                JOIN cua_hang ch ON ch.ma_cua_hang = hd.ma_cua_hang
                WHERE hd.ma_khach_hang = :customerId
                ORDER BY hd.ngay_lap DESC
                LIMIT 30
                """, Map.of("customerId", customerId));
    }
}
