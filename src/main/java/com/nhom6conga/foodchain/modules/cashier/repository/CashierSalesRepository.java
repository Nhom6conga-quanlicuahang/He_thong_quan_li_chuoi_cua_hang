package com.nhom6conga.foodchain.modules.cashier.repository;

import com.nhom6conga.foodchain.modules.cashier.dto.CashierCheckoutRequest;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class CashierSalesRepository {
    private final NamedParameterJdbcTemplate jdbc;

    public CashierSalesRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record CashierContext(Long accountId, Long employeeId, Long storeId, String storeName,
                                 Long activeShiftId, String shiftName, String shiftStatus) {}
    public record Product(Long id, String code, String barcode, String name, String unit,
                          BigDecimal price, BigDecimal stock, BigDecimal minStock) {}
    public record Customer(Long id, String code, String name, String phone, BigDecimal points) {}
    public record StockRow(Long lotId, BigDecimal quantity, LocalDate expiry) {}
    public record Promotion(Long id, String code, String name, String discountType, BigDecimal discountValue,
                            BigDecimal maxDiscount, BigDecimal minOrder, BigDecimal budgetRemaining,
                            Long productId) {}
    public record Voucher(Long id, String code, String name, String discountType, BigDecimal discountValue,
                          BigDecimal minOrder, BigDecimal maxDiscount) {}
    public record PromotionApplication(Long promotionId, BigDecimal amount) {}
    public record InvoiceItemAmount(Long productId, BigDecimal amount) {}
    public record InvoiceLine(long lineId, Long productId, BigDecimal amount) {}
    public record InvoiceLineDiscount(long lineId, BigDecimal amount) {}
    public record PendingQrInvoice(Long invoiceId, Long paymentId, String invoiceCode, BigDecimal total,
                                   BigDecimal subtotal, Long customerId, Long voucherKhId) {
        public PendingQrInvoice(Long invoiceId, Long paymentId, String invoiceCode, BigDecimal total) {
            this(invoiceId, paymentId, invoiceCode, total, total, null, null);
        }
    }

    public CashierContext context(String username) {
        String sql = """
                SELECT tk.ma_tai_khoan, tk.ma_nhan_vien, nv.ma_cua_hang, ch.ten_cua_hang,
                       ca.ma_ca_lam, clv.ten_ca, ca.trang_thai AS trang_thai_ca,
                       ca.bat_dau_luc, ca.ket_thuc_luc
                FROM tai_khoan tk
                JOIN nhan_vien nv ON nv.ma_nhan_vien = tk.ma_nhan_vien
                LEFT JOIN cua_hang ch ON ch.ma_cua_hang = nv.ma_cua_hang
                LEFT JOIN ca_lam_thuc_te ca ON ca.ma_nhan_vien = nv.ma_nhan_vien
                    AND ca.ngay_lam = CURRENT_DATE() AND ca.trang_thai = 'DANG_MO'
                    AND ca.bat_dau_luc IS NOT NULL AND ca.ket_thuc_luc IS NULL
                LEFT JOIN ca_lam_viec clv ON clv.ma_ca = ca.ma_ca
                WHERE tk.ten_dang_nhap = :username AND tk.trang_thai = 'HOAT_DONG'
                ORDER BY ca.ma_ca_lam DESC LIMIT 1
                """;
        List<CashierContext> rows = jdbc.query(sql, Map.of("username", username), (rs, i) -> {
            long shift = rs.getLong("ma_ca_lam");
            Long activeShift = rs.wasNull() ? null : shift;
            return new CashierContext(rs.getLong("ma_tai_khoan"), rs.getLong("ma_nhan_vien"),
                    rs.getLong("ma_cua_hang"), rs.getString("ten_cua_hang"), activeShift,
                    rs.getString("ten_ca"), rs.getString("trang_thai_ca"));
        });
        if (rows.isEmpty() || rows.getFirst().storeId() == 0) {
            throw new IllegalArgumentException("Tài khoản thu ngân chưa được gắn với nhân viên và cửa hàng.");
        }
        return rows.getFirst();
    }

    public List<Product> listStoreProducts(Long storeId) {
        String sql = """
                SELECT sp.ma_san_pham, sp.ma_san_pham_code, sp.ma_vach, sp.ten_san_pham,
                       dvt.ten_don_vi, sp.gia_ban, sp.muc_ton_toi_thieu,
                       COALESCE(SUM(CASE WHEN tk.ma_lo_hang IS NULL OR lh.han_su_dung IS NULL
                                              OR lh.han_su_dung >= CURRENT_DATE() THEN tk.so_luong ELSE 0 END), 0) AS ton
                FROM san_pham sp
                JOIN don_vi_tinh dvt ON dvt.ma_don_vi = sp.ma_don_vi
                JOIN kho k ON k.ma_cua_hang = :storeId AND k.trang_thai = 'HOAT_DONG'
                LEFT JOIN ton_kho tk ON tk.ma_kho = k.ma_kho AND tk.ma_san_pham = sp.ma_san_pham
                LEFT JOIN lo_hang lh ON lh.ma_lo_hang = tk.ma_lo_hang
                WHERE sp.trang_thai = 'DANG_KINH_DOANH'
                GROUP BY sp.ma_san_pham, sp.ma_san_pham_code, sp.ma_vach,
                         sp.ten_san_pham, dvt.ten_don_vi, sp.gia_ban, sp.muc_ton_toi_thieu
                ORDER BY sp.ten_san_pham
                LIMIT 60
                """;
        return jdbc.query(sql, Map.of("storeId", storeId), (rs, i) -> new Product(
                rs.getLong("ma_san_pham"),
                rs.getString("ma_san_pham_code"),
                rs.getString("ma_vach"),
                rs.getString("ten_san_pham"),
                rs.getString("ten_don_vi"),
                rs.getBigDecimal("gia_ban"),
                rs.getBigDecimal("ton"),
                rs.getBigDecimal("muc_ton_toi_thieu")));
    }

    public List<Product> searchProducts(Long storeId, String keyword, int limit) {
        String sql = """
                SELECT sp.ma_san_pham, sp.ma_san_pham_code, sp.ma_vach, sp.ten_san_pham,
                       dvt.ten_don_vi, sp.gia_ban, sp.muc_ton_toi_thieu,
                       COALESCE(SUM(CASE WHEN tk.ma_lo_hang IS NULL OR lh.han_su_dung IS NULL
                                              OR lh.han_su_dung >= CURRENT_DATE() THEN tk.so_luong ELSE 0 END), 0) AS ton
                FROM san_pham sp
                JOIN don_vi_tinh dvt ON dvt.ma_don_vi = sp.ma_don_vi
                JOIN kho k ON k.ma_cua_hang = :storeId AND k.trang_thai = 'HOAT_DONG'
                LEFT JOIN ton_kho tk ON tk.ma_kho = k.ma_kho AND tk.ma_san_pham = sp.ma_san_pham
                LEFT JOIN lo_hang lh ON lh.ma_lo_hang = tk.ma_lo_hang
                WHERE sp.trang_thai = 'DANG_KINH_DOANH'
                  AND (sp.ma_vach = :exact OR sp.ma_san_pham_code = :exact
                       OR sp.ten_san_pham LIKE :pattern OR sp.ma_vach LIKE :pattern
                       OR sp.ma_san_pham_code LIKE :pattern)
                GROUP BY sp.ma_san_pham, sp.ma_san_pham_code, sp.ma_vach,
                         sp.ten_san_pham, dvt.ten_don_vi, sp.gia_ban, sp.muc_ton_toi_thieu
                ORDER BY CASE WHEN sp.ma_vach = :exact THEN 0
                              WHEN sp.ma_san_pham_code = :exact THEN 1 ELSE 2 END,
                         sp.ten_san_pham
                LIMIT :limit
                """;
        var params = new MapSqlParameterSource().addValue("storeId", storeId)
                .addValue("exact", keyword).addValue("pattern", "%" + keyword + "%")
                .addValue("limit", limit);
        return jdbc.query(sql, params, (rs, i) -> new Product(rs.getLong("ma_san_pham"),
                rs.getString("ma_san_pham_code"), rs.getString("ma_vach"), rs.getString("ten_san_pham"),
                rs.getString("ten_don_vi"), rs.getBigDecimal("gia_ban"), rs.getBigDecimal("ton"),
                rs.getBigDecimal("muc_ton_toi_thieu")));
    }

    public List<Customer> searchCustomers(String keyword) {
        String sql = """
                SELECT kh.ma_khach_hang, kh.ma_khach_hang_code, kh.ho_ten, kh.so_dien_thoai,
                       COALESCE(sd.diem_hien_co, 0) AS diem_hien_co
                FROM khach_hang kh
                LEFT JOIN so_du_diem sd ON sd.ma_khach_hang = kh.ma_khach_hang
                WHERE kh.trang_thai = 'HOAT_DONG'
                  AND (kh.so_dien_thoai LIKE :pattern OR kh.ma_khach_hang_code LIKE :pattern
                       OR kh.ho_ten LIKE :pattern)
                ORDER BY kh.ho_ten LIMIT 10
                """;
        return jdbc.query(sql, Map.of("pattern", "%" + keyword + "%"),
                (rs, i) -> new Customer(rs.getLong("ma_khach_hang"), rs.getString("ma_khach_hang_code"),
                        rs.getString("ho_ten"), rs.getString("so_dien_thoai"), rs.getBigDecimal("diem_hien_co")));
    }

    public boolean customerExists(Long customerId) {
        Integer found = jdbc.queryForObject("SELECT COUNT(*) FROM khach_hang WHERE ma_khach_hang=:id AND trang_thai='HOAT_DONG'",
                Map.of("id", customerId), Integer.class);
        return found != null && found > 0;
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
                ORDER BY v.ngay_het_han, v.ma_voucher_code
                """, Map.of("customerId", customerId));
    }

    public Voucher usableVoucher(Long voucherKhId, Long customerId, boolean lockRow) {
        if (voucherKhId == null || customerId == null) return null;
        String sql = """
                SELECT vkh.ma_voucher_kh, v.ma_voucher_code, v.ten_voucher,
                       v.loai_giam, v.gia_tri_giam, v.gia_tri_don_toi_thieu, v.giam_toi_da
                FROM voucher_khach_hang vkh
                JOIN voucher v ON v.ma_voucher = vkh.ma_voucher
                WHERE vkh.ma_voucher_kh = :voucherKhId
                  AND vkh.ma_khach_hang = :customerId
                  AND vkh.trang_thai = 'CHUA_DUNG'
                  AND v.trang_thai = 'HOAT_DONG'
                  AND CURRENT_DATE() BETWEEN v.ngay_bat_dau AND v.ngay_het_han
                """ + (lockRow ? " FOR UPDATE" : "");
        List<Voucher> vouchers = jdbc.query(sql, Map.of("voucherKhId", voucherKhId, "customerId", customerId),
                (rs, i) -> new Voucher(rs.getLong("ma_voucher_kh"), rs.getString("ma_voucher_code"),
                        rs.getString("ten_voucher"), rs.getString("loai_giam"),
                        rs.getBigDecimal("gia_tri_giam"), rs.getBigDecimal("gia_tri_don_toi_thieu"),
                        rs.getBigDecimal("giam_toi_da")));
        return vouchers.isEmpty() ? null : vouchers.getFirst();
    }

    public Voucher voucherUsedByInvoice(Long invoiceId) {
        List<Voucher> vouchers = jdbc.query("""
                SELECT vkh.ma_voucher_kh, v.ma_voucher_code, v.ten_voucher,
                       v.loai_giam, v.gia_tri_giam, v.gia_tri_don_toi_thieu, v.giam_toi_da
                FROM su_dung_voucher sv
                JOIN voucher_khach_hang vkh ON vkh.ma_voucher_kh = sv.ma_voucher_kh
                JOIN voucher v ON v.ma_voucher = vkh.ma_voucher
                WHERE sv.ma_hoa_don = :invoiceId
                LIMIT 1
                """, Map.of("invoiceId", invoiceId),
                (rs, i) -> new Voucher(rs.getLong("ma_voucher_kh"), rs.getString("ma_voucher_code"),
                        rs.getString("ten_voucher"), rs.getString("loai_giam"),
                        rs.getBigDecimal("gia_tri_giam"), rs.getBigDecimal("gia_tri_don_toi_thieu"),
                        rs.getBigDecimal("giam_toi_da")));
        return vouchers.isEmpty() ? null : vouchers.getFirst();
    }

    public List<Promotion> activePromotions(Long storeId, List<Long> productIds, boolean lockRows) {
        if (productIds == null || productIds.isEmpty()) return List.of();
        String sql = """
                SELECT km.ma_khuyen_mai, km.ma_khuyen_mai_code, km.ten_khuyen_mai,
                       km.loai_giam, km.gia_tri_giam, km.giam_toi_da, km.don_toi_thieu,
                       CASE WHEN km.ngan_sach IS NULL THEN NULL
                            ELSE GREATEST(0, km.ngan_sach - COALESCE((
                                SELECT SUM(ap.so_tien_giam)
                                FROM ap_dung_khuyen_mai ap
                                WHERE ap.ma_khuyen_mai = km.ma_khuyen_mai
                            ), 0)) END AS ngan_sach_con_lai,
                       ks.ma_san_pham
                FROM chuong_trinh_khuyen_mai km
                JOIN km_san_pham ks ON ks.ma_khuyen_mai = km.ma_khuyen_mai
                WHERE ks.ma_san_pham IN (:productIds)
                  AND km.trang_thai = 'DANG_AP_DUNG'
                  AND CURRENT_TIMESTAMP BETWEEN km.bat_dau AND km.ket_thuc
                  AND EXISTS (
                      SELECT 1 FROM ton_kho tk
                      JOIN kho k ON k.ma_kho = tk.ma_kho
                      WHERE tk.ma_san_pham = ks.ma_san_pham
                        AND k.ma_cua_hang = :storeId
                  )
                ORDER BY km.ma_khuyen_mai, ks.ma_san_pham
                """ + (lockRows ? " FOR UPDATE" : "");
        return jdbc.query(sql, new MapSqlParameterSource()
                        .addValue("productIds", productIds)
                        .addValue("storeId", storeId),
                (rs, i) -> new Promotion(rs.getLong("ma_khuyen_mai"), rs.getString("ma_khuyen_mai_code"),
                        rs.getString("ten_khuyen_mai"), rs.getString("loai_giam"),
                        rs.getBigDecimal("gia_tri_giam"), rs.getBigDecimal("giam_toi_da"),
                        rs.getBigDecimal("don_toi_thieu"), rs.getBigDecimal("ngan_sach_con_lai"),
                        rs.getLong("ma_san_pham")));
    }

    public Product productForSale(Long storeId, Long productId) {
        List<Product> products = jdbc.query("""
                SELECT sp.ma_san_pham, sp.ma_san_pham_code, sp.ma_vach, sp.ten_san_pham,
                       dvt.ten_don_vi, sp.gia_ban, sp.muc_ton_toi_thieu,
                       COALESCE(SUM(CASE WHEN tk.ma_lo_hang IS NULL OR lh.han_su_dung IS NULL
                                              OR lh.han_su_dung >= CURRENT_DATE() THEN tk.so_luong ELSE 0 END),0) ton
                FROM san_pham sp JOIN don_vi_tinh dvt ON dvt.ma_don_vi=sp.ma_don_vi
                JOIN kho k ON k.ma_cua_hang=:store AND k.trang_thai='HOAT_DONG'
                LEFT JOIN ton_kho tk ON tk.ma_kho=k.ma_kho AND tk.ma_san_pham=sp.ma_san_pham
                LEFT JOIN lo_hang lh ON lh.ma_lo_hang=tk.ma_lo_hang
                WHERE sp.ma_san_pham=:product AND sp.trang_thai='DANG_KINH_DOANH'
                GROUP BY sp.ma_san_pham,sp.ma_san_pham_code,sp.ma_vach,sp.ten_san_pham,dvt.ten_don_vi,sp.gia_ban,sp.muc_ton_toi_thieu
                """, Map.of("store", storeId, "product", productId), (rs, i) -> new Product(
                rs.getLong("ma_san_pham"), rs.getString("ma_san_pham_code"), rs.getString("ma_vach"),
                rs.getString("ten_san_pham"), rs.getString("ten_don_vi"), rs.getBigDecimal("gia_ban"),
                rs.getBigDecimal("ton"), rs.getBigDecimal("muc_ton_toi_thieu")));
        if (products.isEmpty()) throw new IllegalArgumentException("Sản phẩm không hoạt động hoặc không thuộc cửa hàng này.");
        return products.getFirst();
    }

    public List<StockRow> lockStock(Long storeId, Long productId) {
        return jdbc.query("""
                SELECT tk.ma_lo_hang, tk.so_luong, lh.han_su_dung
                FROM ton_kho tk JOIN kho k ON k.ma_kho=tk.ma_kho
                LEFT JOIN lo_hang lh ON lh.ma_lo_hang=tk.ma_lo_hang
                WHERE k.ma_cua_hang=:store AND tk.ma_san_pham=:product AND tk.so_luong>0
                  AND (lh.han_su_dung IS NULL OR lh.han_su_dung >= CURRENT_DATE())
                ORDER BY lh.han_su_dung IS NULL, lh.han_su_dung, tk.ma_ton_kho
                FOR UPDATE
                """, Map.of("store", storeId, "product", productId), (rs, i) -> {
            long lot = rs.getLong("ma_lo_hang"); Long lotId = rs.wasNull() ? null : lot;
            Date expiry = rs.getDate("han_su_dung");
            return new StockRow(lotId, rs.getBigDecimal("so_luong"), expiry == null ? null : expiry.toLocalDate());
        });
    }

    public long createInvoice(CashierContext context, Long customerId, BigDecimal subtotal,
                              BigDecimal discount, BigDecimal total, String code) {
        var params = new MapSqlParameterSource().addValue("code", code).addValue("store", context.storeId())
                .addValue("shift", context.activeShiftId()).addValue("employee", context.employeeId())
                .addValue("customer", customerId).addValue("subtotal", subtotal)
                .addValue("discount", discount).addValue("total", total);
        var key = new GeneratedKeyHolder();
        jdbc.update("""
                INSERT INTO hoa_don(ma_hoa_don_code,ma_cua_hang,ma_ca_lam,ma_nhan_vien,ma_khach_hang,
                    ngay_lap,tong_tien_hang,tien_giam,diem_su_dung,tong_thanh_toan,trang_thai)
                VALUES(:code,:store,:shift,:employee,:customer,CURRENT_TIMESTAMP,:subtotal,:discount,0,:total,'CHO_THANH_TOAN')
                """, params, key, new String[]{"ma_hoa_don"});
        return key.getKey().longValue();
    }

    public void addInvoiceLine(long invoiceId, Product product, StockRow stock, BigDecimal quantity,
                               BigDecimal amount, BigDecimal discount) {
        jdbc.update("""
                INSERT INTO ct_hoa_don(ma_hoa_don,ma_san_pham,ma_lo_hang,ten_san_pham_luc_ban,
                    don_vi_luc_ban,so_luong,don_gia,tien_giam,thanh_tien)
                VALUES(:invoice,:product,:lot,:name,:unit,:quantity,:price,:discount,:amount-:discount)
                """, new MapSqlParameterSource().addValue("invoice", invoiceId).addValue("product", product.id())
                .addValue("lot", stock.lotId()).addValue("name", product.name()).addValue("unit", product.unit())
                .addValue("quantity", quantity).addValue("price", product.price()).addValue("amount", amount)
                .addValue("discount", discount));
    }

    public void recordPromotionApplications(long invoiceId, List<PromotionApplication> applications) {
        for (PromotionApplication application : applications) {
            jdbc.update("""
                    INSERT INTO ap_dung_khuyen_mai(ma_hoa_don, ma_khuyen_mai, so_tien_giam)
                    VALUES(:invoiceId, :promotionId, :amount)
                    """, Map.of("invoiceId", invoiceId, "promotionId", application.promotionId(),
                    "amount", application.amount()));
        }
    }

    public void replacePromotionApplications(long invoiceId, List<PromotionApplication> applications) {
        jdbc.update("DELETE FROM ap_dung_khuyen_mai WHERE ma_hoa_don = :invoiceId",
                Map.of("invoiceId", invoiceId));
        recordPromotionApplications(invoiceId, applications);
    }

    public void consumeVoucher(Long voucherKhId, long invoiceId, BigDecimal discount, BigDecimal total) {
        int updated = jdbc.update("""
                UPDATE voucher_khach_hang
                SET trang_thai = 'DA_DUNG'
                WHERE ma_voucher_kh = :voucherId AND trang_thai = 'CHUA_DUNG'
                """, Map.of("voucherId", voucherKhId));
        if (updated != 1) {
            throw new IllegalArgumentException("Voucher vừa được sử dụng ở hóa đơn khác; vui lòng kiểm tra lại.");
        }
        jdbc.update("""
                INSERT INTO su_dung_voucher(ma_voucher_kh, ma_hoa_don, so_tien_giam, so_tien_thanh_toan_cuoi)
                VALUES(:voucherId, :invoiceId, :discount, :total)
                """, new MapSqlParameterSource().addValue("voucherId", voucherKhId)
                .addValue("invoiceId", invoiceId).addValue("discount", discount).addValue("total", total));
    }

    public void updateVoucherUsage(long invoiceId, BigDecimal discount, BigDecimal total) {
        jdbc.update("""
                UPDATE su_dung_voucher
                SET so_tien_giam = :discount, so_tien_thanh_toan_cuoi = :total
                WHERE ma_hoa_don = :invoiceId
                """, new MapSqlParameterSource().addValue("invoiceId", invoiceId)
                .addValue("discount", discount).addValue("total", total));
    }

    public List<InvoiceItemAmount> invoiceItemAmounts(long invoiceId) {
        return jdbc.query("""
                SELECT ma_san_pham, SUM(thanh_tien + tien_giam) AS amount
                FROM ct_hoa_don
                WHERE ma_hoa_don = :invoiceId
                GROUP BY ma_san_pham
                """, Map.of("invoiceId", invoiceId),
                (rs, i) -> new InvoiceItemAmount(rs.getLong("ma_san_pham"), rs.getBigDecimal("amount")));
    }

    public List<InvoiceLine> invoiceLines(long invoiceId) {
        return jdbc.query("""
                SELECT ma_ct_hoa_don, ma_san_pham, thanh_tien + tien_giam AS amount
                FROM ct_hoa_don
                WHERE ma_hoa_don = :invoiceId
                ORDER BY ma_ct_hoa_don
                """, Map.of("invoiceId", invoiceId),
                (rs, i) -> new InvoiceLine(rs.getLong("ma_ct_hoa_don"), rs.getLong("ma_san_pham"),
                        rs.getBigDecimal("amount")));
    }

    public void updateInvoiceLineDiscounts(long invoiceId, List<InvoiceLineDiscount> discounts) {
        jdbc.update("""
                UPDATE ct_hoa_don
                SET thanh_tien = thanh_tien + tien_giam, tien_giam = 0
                WHERE ma_hoa_don = :invoiceId
                """,
                Map.of("invoiceId", invoiceId));
        for (InvoiceLineDiscount discount : discounts) {
            jdbc.update("""
                    UPDATE ct_hoa_don
                    SET tien_giam = :discount, thanh_tien = thanh_tien - :discount
                    WHERE ma_ct_hoa_don = :lineId AND ma_hoa_don = :invoiceId
                    """, new MapSqlParameterSource().addValue("lineId", discount.lineId())
                    .addValue("invoiceId", invoiceId).addValue("discount", discount.amount()));
        }
    }

    public BigDecimal deductStock(Long storeId, Long productId, StockRow row, BigDecimal quantity, String invoiceCode) {
        var p = new MapSqlParameterSource().addValue("store", storeId).addValue("product", productId).addValue("lot", row.lotId());
        int changed = jdbc.update("""
                UPDATE ton_kho tk JOIN kho k ON k.ma_kho=tk.ma_kho
                SET tk.so_luong=tk.so_luong-:quantity
                WHERE k.ma_cua_hang=:store AND tk.ma_san_pham=:product
                  AND ((:lot IS NULL AND tk.ma_lo_hang IS NULL) OR tk.ma_lo_hang=:lot)
                  AND tk.so_luong>=:quantity
                """, p.addValue("quantity", quantity));
        if (changed == 0) throw new IllegalArgumentException("Tồn kho vừa thay đổi; vui lòng quét lại sản phẩm.");
        BigDecimal after = jdbc.queryForObject("""
                SELECT so_luong FROM ton_kho tk JOIN kho k ON k.ma_kho=tk.ma_kho
                WHERE k.ma_cua_hang=:store AND tk.ma_san_pham=:product
                  AND ((:lot IS NULL AND tk.ma_lo_hang IS NULL) OR tk.ma_lo_hang=:lot)
                """, p, BigDecimal.class);
        jdbc.update("""
                INSERT INTO bien_dong_ton_kho(ma_kho,ma_san_pham,ma_lo_hang,loai_bien_dong,
                    so_luong_thay_doi,ton_sau,loai_chung_tu,ma_chung_tu)
                SELECT k.ma_kho,:product,:lot,'BAN',:delta,:after,'HOA_DON',:invoice
                FROM kho k WHERE k.ma_cua_hang=:store AND k.trang_thai='HOAT_DONG'
                """, p.addValue("delta", quantity.negate()).addValue("after", after).addValue("invoice", invoiceCode));
        return after;
    }

    public long recordPayment(long invoiceId, CashierContext cashier, BigDecimal amount,
                              String method, String bankReference) {
        String paymentStatus = "TIEN_MAT".equals(method) ? "DA_THANH_TOAN" : "CHO_THANH_TOAN";
        var key = new GeneratedKeyHolder();
        jdbc.update("""
                INSERT INTO thanh_toan(ma_hoa_don,phuong_thuc,so_tien,ma_giao_dich_ngan_hang,
                    xac_nhan_boi,xac_nhan_luc,trang_thai)
                VALUES(:invoice,:method,:amount,:reference,
                    CASE WHEN :status='DA_THANH_TOAN' THEN :account ELSE NULL END,
                    CASE WHEN :status='DA_THANH_TOAN' THEN CURRENT_TIMESTAMP ELSE NULL END,:status)
                """, new MapSqlParameterSource().addValue("invoice", invoiceId).addValue("method", method)
                .addValue("amount", amount).addValue("reference", bankReference).addValue("account", cashier.accountId())
                .addValue("status", paymentStatus), key, new String[]{"ma_thanh_toan"});
        if ("TIEN_MAT".equals(method)) {
            jdbc.update("UPDATE hoa_don SET trang_thai='DA_THANH_TOAN' WHERE ma_hoa_don=:id", Map.of("id", invoiceId));
        }
        Number paymentId = key.getKey();
        if (paymentId == null) {
            throw new IllegalStateException("Không thể lấy mã giao dịch thanh toán vừa tạo.");
        }
        return paymentId.longValue();
    }

    public Optional<PendingQrInvoice> lockPendingQrInvoice(
            String invoiceCode, Long paymentId, CashierContext cashier, boolean demoMode) {
        List<PendingQrInvoice> invoices = jdbc.query("""
                SELECT hd.ma_hoa_don, tt.ma_thanh_toan, hd.ma_hoa_don_code,
                       hd.tong_thanh_toan, hd.tong_tien_hang, hd.ma_khach_hang,
                       sv.ma_voucher_kh
                FROM hoa_don hd
                JOIN thanh_toan tt ON tt.ma_hoa_don = hd.ma_hoa_don
                LEFT JOIN su_dung_voucher sv ON sv.ma_hoa_don = hd.ma_hoa_don
                WHERE hd.ma_hoa_don_code = :invoiceCode
                  AND tt.ma_thanh_toan = :paymentId
                  AND hd.ma_cua_hang = :storeId
                  AND hd.ma_nhan_vien = :employeeId
                  AND hd.trang_thai = 'CHO_THANH_TOAN'
                  AND tt.phuong_thuc = 'QR_NGAN_HANG'
                  AND tt.trang_thai = 'CHO_THANH_TOAN'
                  AND (
                      (:demoMode = TRUE AND tt.ma_giao_dich_ngan_hang LIKE 'DEMO:PENDING:%')
                      OR (:demoMode = FALSE
                          AND COALESCE(tt.ma_giao_dich_ngan_hang, '') NOT LIKE 'DEMO:%')
                  )
                ORDER BY tt.ma_thanh_toan DESC
                LIMIT 1
                FOR UPDATE
                """, new MapSqlParameterSource()
                .addValue("invoiceCode", invoiceCode)
                .addValue("paymentId", paymentId)
                .addValue("storeId", cashier.storeId())
                .addValue("employeeId", cashier.employeeId())
                .addValue("demoMode", demoMode), (rs, i) -> new PendingQrInvoice(
                rs.getLong("ma_hoa_don"),
                rs.getLong("ma_thanh_toan"),
                rs.getString("ma_hoa_don_code"),
                rs.getBigDecimal("tong_thanh_toan"),
                rs.getBigDecimal("tong_tien_hang"),
                rs.getObject("ma_khach_hang", Long.class),
                rs.getObject("ma_voucher_kh", Long.class)));
        return invoices.stream().findFirst();
    }

    public boolean markPendingQrPaymentFailed(
            PendingQrInvoice invoice, boolean demoMode, String failureReference) {
        int updated = jdbc.update("""
                UPDATE thanh_toan
                SET trang_thai = 'THAT_BAI',
                    ma_giao_dich_ngan_hang = :failureReference
                WHERE ma_thanh_toan = :paymentId
                  AND ma_hoa_don = :invoiceId
                  AND phuong_thuc = 'QR_NGAN_HANG'
                  AND trang_thai = 'CHO_THANH_TOAN'
                  AND (
                      (:demoMode = TRUE AND ma_giao_dich_ngan_hang LIKE 'DEMO:PENDING:%')
                      OR (:demoMode = FALSE
                          AND COALESCE(ma_giao_dich_ngan_hang, '') NOT LIKE 'DEMO:%')
                  )
                """, new MapSqlParameterSource()
                .addValue("failureReference", failureReference)
                .addValue("paymentId", invoice.paymentId())
                .addValue("invoiceId", invoice.invoiceId())
                .addValue("demoMode", demoMode));
        return updated == 1;
    }

    public boolean updatePendingInvoiceAmounts(PendingQrInvoice invoice, CashierContext cashier,
                                               BigDecimal subtotal, BigDecimal discount, BigDecimal total) {
        int updated = jdbc.update("""
                UPDATE hoa_don
                SET tong_tien_hang = :subtotal,
                    tien_giam = :discount,
                    tong_thanh_toan = :total
                WHERE ma_hoa_don = :invoiceId
                  AND ma_hoa_don_code = :invoiceCode
                  AND ma_cua_hang = :storeId
                  AND ma_nhan_vien = :employeeId
                  AND trang_thai = 'CHO_THANH_TOAN'
                """, new MapSqlParameterSource()
                .addValue("subtotal", subtotal)
                .addValue("discount", discount)
                .addValue("total", total)
                .addValue("invoiceId", invoice.invoiceId())
                .addValue("invoiceCode", invoice.invoiceCode())
                .addValue("storeId", cashier.storeId())
                .addValue("employeeId", cashier.employeeId()));
        return updated == 1;
    }

    public boolean confirmBankTransfer(String invoiceCode, Long paymentId, CashierContext cashier,
                                      String bankReference, boolean demoMode) {
        var params = new MapSqlParameterSource()
                .addValue("invoiceCode", invoiceCode)
                .addValue("paymentId", paymentId)
                .addValue("storeId", cashier.storeId())
                .addValue("employeeId", cashier.employeeId())
                .addValue("accountId", cashier.accountId())
                .addValue("bankReference", bankReference)
                .addValue("demoMode", demoMode);
        int updated = jdbc.update("""
                UPDATE thanh_toan tt
                JOIN hoa_don hd ON hd.ma_hoa_don = tt.ma_hoa_don
                SET tt.ma_giao_dich_ngan_hang = :bankReference,
                    tt.trang_thai = 'DA_THANH_TOAN',
                    tt.xac_nhan_boi = :accountId,
                    tt.xac_nhan_luc = CURRENT_TIMESTAMP
                WHERE hd.ma_hoa_don_code = :invoiceCode
                  AND tt.ma_thanh_toan = :paymentId
                  AND hd.ma_cua_hang = :storeId
                  AND hd.ma_nhan_vien = :employeeId
                  AND tt.phuong_thuc = 'QR_NGAN_HANG'
                  AND tt.trang_thai = 'CHO_THANH_TOAN'
                  AND (
                      (:demoMode = TRUE AND tt.ma_giao_dich_ngan_hang LIKE 'DEMO:PENDING:%')
                      OR (:demoMode = FALSE
                          AND COALESCE(tt.ma_giao_dich_ngan_hang, '') NOT LIKE 'DEMO:PENDING:%')
                  )
                """, params);
        if (updated != 1) {
            return false;
        }

        jdbc.update("""
                UPDATE hoa_don
                SET trang_thai = 'DA_THANH_TOAN'
                WHERE ma_hoa_don_code = :invoiceCode AND trang_thai = 'CHO_THANH_TOAN'
                """, Map.of("invoiceCode", invoiceCode));
        String receiptDescription = bankReference != null && bankReference.startsWith("DEMO:")
                ? "Mô phỏng thanh toán QR hóa đơn bán lẻ"
                : "Thanh toán VietQR hóa đơn bán lẻ";
        jdbc.update("""
                INSERT INTO phieu_thu
                    (so_phieu_thu, ma_cua_hang, ma_hoa_don, ma_nguoi_lap, so_tien, noi_dung)
                SELECT CONCAT('PT-', hd.ma_hoa_don_code), hd.ma_cua_hang, hd.ma_hoa_don,
                       :accountId, hd.tong_thanh_toan, :description
                FROM hoa_don hd
                WHERE hd.ma_hoa_don_code = :invoiceCode
                ON DUPLICATE KEY UPDATE ma_hoa_don = VALUES(ma_hoa_don)
                """, new MapSqlParameterSource()
                .addValue("invoiceCode", invoiceCode)
                .addValue("accountId", cashier.accountId())
                .addValue("description", receiptDescription));
        return true;
    }

    public void recordCashReceipt(long invoiceId, CashierContext context, BigDecimal amount, String invoiceCode) {
        recordCashReceipt(invoiceId, context, amount, invoiceCode, "Thanh toán hóa đơn bán lẻ");
    }

    public void recordCashReceipt(
            long invoiceId, CashierContext context, BigDecimal amount, String invoiceCode, String description) {
        jdbc.update("""
                INSERT INTO phieu_thu(so_phieu_thu,ma_cua_hang,ma_hoa_don,ma_nguoi_lap,so_tien,noi_dung)
                VALUES(:code,:store,:invoice,:account,:amount,:description)
                """, new MapSqlParameterSource().addValue("code", "PT-" + invoiceCode).addValue("store", context.storeId())
                .addValue("invoice", invoiceId).addValue("account", context.accountId()).addValue("amount", amount)
                .addValue("description", description));
    }

    public List<Map<String, Object>> recentInvoices(Long storeId, Long employeeId) {
        return jdbc.queryForList("""
                SELECT ma_hoa_don_code AS invoiceCode, ngay_lap AS createdAt,
                       tong_thanh_toan AS total, trang_thai AS status
                FROM hoa_don WHERE ma_cua_hang=:store AND ma_nhan_vien=:employee
                ORDER BY ngay_lap DESC LIMIT 8
                """, Map.of("store", storeId, "employee", employeeId));
    }
}
