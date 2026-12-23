package com.nhom6conga.foodchain.modules.store.repository;

import com.nhom6conga.foodchain.modules.store.dto.TonKhoResponse.SanPhamTonKhoResponse;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Repository
@org.springframework.stereotype.Component("storeTonKhoRepository")
public class TonKhoRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public TonKhoRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record KhoScope(
            Long maKho,
            String maKhoCode,
            String tenKho,
            Long maCuaHang,
            String maCuaHangCode,
            String tenCuaHang
    ) {
    }

    // Xác định kho mà tài khoản quản lý được phép truy cập.
    public List<KhoScope> layKhoTheoTaiKhoan(String tenDangNhap) {

        String sql = """
                SELECT
                    k.ma_kho,
                    k.ma_kho_code,
                    k.ten_kho,
                    ch.ma_cua_hang,
                    ch.ma_cua_hang_code,
                    ch.ten_cua_hang
                FROM tai_khoan tk
                JOIN tai_khoan_vai_tro tv
                    ON tv.ma_tai_khoan = tk.ma_tai_khoan
                JOIN vai_tro vt
                    ON vt.ma_vai_tro = tv.ma_vai_tro
                JOIN cua_hang ch
                    ON ch.ma_cua_hang = tv.ma_pham_vi
                JOIN kho k
                    ON k.ma_cua_hang = ch.ma_cua_hang
                WHERE tk.ten_dang_nhap = :tenDangNhap
                  AND tk.trang_thai = 'HOAT_DONG'
                  AND vt.ma_vai_tro_code = 'STORE_MANAGER'
                  AND vt.trang_thai = 'HOAT_DONG'
                  AND tv.pham_vi_loai = 'CUA_HANG'
                  AND ch.trang_thai = 'HOAT_DONG'
                  AND k.trang_thai = 'HOAT_DONG'
                """;

        return jdbc.query(
                sql,
                new MapSqlParameterSource("tenDangNhap", tenDangNhap),
                (rs, rowNum) -> new KhoScope(
                        rs.getLong("ma_kho"),
                        rs.getString("ma_kho_code"),
                        rs.getString("ten_kho"),
                        rs.getLong("ma_cua_hang"),
                        rs.getString("ma_cua_hang_code"),
                        rs.getString("ten_cua_hang")
                )
        );
    }

    @Transactional
    public String taoDeNghiNhap(KhoScope kho, Long maTaiKhoan, Long maSanPham,
                                BigDecimal soLuong, String lyDo) {
        String code = "DN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        jdbc.update("""
                INSERT INTO de_nghi_nhap_hang(ma_kho,ma_nguoi_de_nghi,so_de_nghi,ngay_de_nghi,trang_thai,ly_do)
                VALUES(:warehouse,:account,:code,NOW(),'CHO_DUYET',:reason)
                """, new MapSqlParameterSource().addValue("warehouse", kho.maKho())
                .addValue("account", maTaiKhoan).addValue("code", code).addValue("reason", lyDo));
        Long requestId = jdbc.queryForObject("SELECT LAST_INSERT_ID()", new MapSqlParameterSource(), Long.class);
        jdbc.update("""
                INSERT INTO ct_de_nghi_nhap(ma_de_nghi,ma_san_pham,so_luong_de_nghi,ghi_chu)
                VALUES(:request,:product,:quantity,:note)
                """, new MapSqlParameterSource().addValue("request", requestId)
                .addValue("product", maSanPham).addValue("quantity", soLuong).addValue("note", "Đề xuất từ màn hình tồn kho"));
        return code;
    }

    public Long layMaTaiKhoan(String tenDangNhap) {
        return jdbc.queryForObject("SELECT ma_tai_khoan FROM tai_khoan WHERE ten_dang_nhap=:username",
                new MapSqlParameterSource("username", tenDangNhap), Long.class);
    }

    // Lấy số lượng tồn và thông tin hạn sử dụng của từng sản phẩm.
    public List<SanPhamTonKhoResponse> layDanhSachTonKho(
            Long maKho,
            LocalDate ngayCanhBao,
            String tuKhoa
    ) {

        String sql = """
                SELECT
                    sp.ma_san_pham,
                    sp.ma_san_pham_code,
                    sp.ten_san_pham,
                    dvt.ten_don_vi,

                    COALESCE(SUM(tk.so_luong), 0) AS so_luong_ton,
                    sp.muc_ton_toi_thieu,

                    CASE
                        WHEN COALESCE(SUM(tk.so_luong), 0) <= 0
                            THEN 'HET_HANG'
                        WHEN COALESCE(SUM(tk.so_luong), 0)
                             < sp.muc_ton_toi_thieu
                            THEN 'TON_THAP'
                        ELSE 'DU_TON'
                    END AS trang_thai_ton,

                    COUNT(DISTINCT CASE
                        WHEN tk.ma_lo_hang IS NOT NULL
                             AND tk.so_luong > 0
                        THEN tk.ma_lo_hang
                    END) AS so_lo_hang,

                    COUNT(DISTINCT CASE
                        WHEN tk.so_luong > 0
                             AND lh.trang_thai = 'DANG_SU_DUNG'
                             AND lh.han_su_dung >= CURRENT_DATE
                             AND lh.han_su_dung <= :ngayCanhBao
                        THEN lh.ma_lo_hang
                    END) AS so_lo_sap_het_han,

                    COUNT(DISTINCT CASE
                        WHEN tk.so_luong > 0
                             AND lh.trang_thai = 'DANG_SU_DUNG'
                             AND lh.han_su_dung < CURRENT_DATE
                        THEN lh.ma_lo_hang
                    END) AS so_lo_da_het_han,

                    MIN(CASE
                        WHEN tk.so_luong > 0
                             AND lh.trang_thai = 'DANG_SU_DUNG'
                             AND lh.han_su_dung >= CURRENT_DATE
                        THEN lh.han_su_dung
                    END) AS han_su_dung_gan_nhat,

                    MAX(tk.cap_nhat_luc) AS cap_nhat_luc

                FROM san_pham sp

                JOIN don_vi_tinh dvt
                    ON dvt.ma_don_vi = sp.ma_don_vi

                LEFT JOIN ton_kho tk
                    ON tk.ma_san_pham = sp.ma_san_pham
                   AND tk.ma_kho = :maKho

                LEFT JOIN lo_hang lh
                    ON lh.ma_lo_hang = tk.ma_lo_hang
                   AND lh.ma_kho = :maKho
                   AND lh.ma_san_pham = sp.ma_san_pham

                WHERE sp.trang_thai = 'DANG_KINH_DOANH'
                  AND (
                      :tuKhoa IS NULL
                      OR sp.ma_san_pham_code LIKE :tuKhoaTim
                      OR sp.ten_san_pham LIKE :tuKhoaTim
                      OR sp.ma_vach LIKE :tuKhoaTim
                  )

                GROUP BY
                    sp.ma_san_pham,
                    sp.ma_san_pham_code,
                    sp.ten_san_pham,
                    dvt.ten_don_vi,
                    sp.muc_ton_toi_thieu

                ORDER BY sp.ten_san_pham
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("maKho", maKho)
                .addValue("ngayCanhBao", Date.valueOf(ngayCanhBao))
                .addValue("tuKhoa", tuKhoa)
                .addValue(
                        "tuKhoaTim",
                        tuKhoa == null ? null : "%" + tuKhoa + "%"
                );

        return jdbc.query(sql, params, (rs, rowNum) -> {

            Date hanSuDung = rs.getDate("han_su_dung_gan_nhat");
            Timestamp capNhat = rs.getTimestamp("cap_nhat_luc");

            return new SanPhamTonKhoResponse(
                    rs.getLong("ma_san_pham"),
                    rs.getString("ma_san_pham_code"),
                    rs.getString("ten_san_pham"),
                    rs.getString("ten_don_vi"),

                    rs.getBigDecimal("so_luong_ton"),
                    rs.getBigDecimal("muc_ton_toi_thieu"),

                    rs.getString("trang_thai_ton"),

                    rs.getInt("so_lo_hang"),
                    rs.getInt("so_lo_sap_het_han"),
                    rs.getInt("so_lo_da_het_han"),

                    hanSuDung == null ? null : hanSuDung.toLocalDate(),
                    capNhat == null ? null : capNhat.toLocalDateTime()
            );
        });
    }
}
