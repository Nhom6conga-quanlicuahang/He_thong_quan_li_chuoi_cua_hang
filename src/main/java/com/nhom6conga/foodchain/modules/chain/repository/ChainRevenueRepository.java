
package com.nhom6conga.foodchain.modules.chain.repository;

import com.nhom6conga.foodchain.modules.chain.dto.ChainUserScopeDTO;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Repository
public class ChainRevenueRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public ChainRevenueRepository(
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 1. Lấy vai trò và phạm vi quản lý của tài khoản
    public List<ChainUserScopeDTO> getUserScopes(String username) {

        String sql = """
            SELECT
                tk.ma_tai_khoan AS maTaiKhoan,
                vt.ma_vai_tro_code AS maVaiTroCode,
                tv.pham_vi_loai AS phamViLoai,
                tv.ma_pham_vi AS maPhamVi
            FROM tai_khoan tk
            JOIN tai_khoan_vai_tro tv
                ON tk.ma_tai_khoan = tv.ma_tai_khoan
            JOIN vai_tro vt
                ON tv.ma_vai_tro = vt.ma_vai_tro
            WHERE tk.ten_dang_nhap = :username
              AND tk.trang_thai = 'HOAT_DONG'
              AND vt.trang_thai = 'HOAT_DONG'
              AND vt.ma_vai_tro_code IN (
                  'CHAIN_MANAGER',
                  'DIRECTOR',
                  'ACCOUNTANT'
              )
            """;

        return jdbcTemplate.query(
            sql,
            Map.of("username", username),
            (rs, rowNum) -> new ChainUserScopeDTO(
                rs.getLong("maTaiKhoan"),
                rs.getString("maVaiTroCode"),
                rs.getString("phamViLoai"),
                rs.getObject("maPhamVi", Long.class)
            )
        );
    }

    // 2. Doanh thu toàn chuỗi
    public List<Map<String, Object>> getRevenueAllAreas(
            LocalDateTime fromDate,
            LocalDateTime toDate) {

        String sql = """
            SELECT
                kv.ma_khu_vuc AS maKhuVuc,
                kv.ten_khu_vuc AS tenKhuVuc,
                ch.ma_cua_hang AS maCuaHang,
                ch.ten_cua_hang AS tenCuaHang,
                COUNT(hd.ma_hoa_don) AS soHoaDon,
                SUM(
                    hd.tong_thanh_toan
                    - COALESCE(ht.tong_hoan, 0)
                ) AS tongDoanhThu

            FROM hoa_don hd

            JOIN cua_hang ch
                ON hd.ma_cua_hang = ch.ma_cua_hang

            JOIN khu_vuc kv
                ON ch.ma_khu_vuc = kv.ma_khu_vuc

            LEFT JOIN (
                SELECT
                    pt.ma_hoa_don,
                    SUM(pht.so_tien) AS tong_hoan
                FROM phieu_tra_hang pt
                JOIN phieu_hoan_tien pht
                    ON pt.ma_tra_hang = pht.ma_tra_hang
                WHERE pht.trang_thai = 'DA_HOAN'
                GROUP BY pt.ma_hoa_don
            ) ht ON hd.ma_hoa_don = ht.ma_hoa_don

            WHERE hd.trang_thai IN (
                'DA_THANH_TOAN',
                'HOAN_MOT_PHAN',
                'DA_HOAN'
            )
              AND hd.ngay_lap >= :fromDate
              AND hd.ngay_lap < :toDate

            GROUP BY
                kv.ma_khu_vuc,
                kv.ten_khu_vuc,
                ch.ma_cua_hang,
                ch.ten_cua_hang

            ORDER BY tongDoanhThu DESC
            """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("fromDate", fromDate)
                .addValue("toDate", toDate);

        return jdbcTemplate.queryForList(sql, params);
    }

    // 3. Doanh thu theo các khu vực được phân công
    public List<Map<String, Object>> getRevenueByAreas(
            LocalDateTime fromDate,
            LocalDateTime toDate,
            List<Long> areaIds) {

        if (areaIds == null || areaIds.isEmpty()) {
            return Collections.emptyList();
        }

        String sql = """
            SELECT
                kv.ma_khu_vuc AS maKhuVuc,
                kv.ten_khu_vuc AS tenKhuVuc,
                ch.ma_cua_hang AS maCuaHang,
                ch.ten_cua_hang AS tenCuaHang,
                COUNT(hd.ma_hoa_don) AS soHoaDon,
                SUM(
                    hd.tong_thanh_toan
                    - COALESCE(ht.tong_hoan, 0)
                ) AS tongDoanhThu

            FROM hoa_don hd

            JOIN cua_hang ch
                ON hd.ma_cua_hang = ch.ma_cua_hang

            JOIN khu_vuc kv
                ON ch.ma_khu_vuc = kv.ma_khu_vuc

            LEFT JOIN (
                SELECT
                    pt.ma_hoa_don,
                    SUM(pht.so_tien) AS tong_hoan
                FROM phieu_tra_hang pt
                JOIN phieu_hoan_tien pht
                    ON pt.ma_tra_hang = pht.ma_tra_hang
                WHERE pht.trang_thai = 'DA_HOAN'
                GROUP BY pt.ma_hoa_don
            ) ht ON hd.ma_hoa_don = ht.ma_hoa_don

            WHERE hd.trang_thai IN (
                'DA_THANH_TOAN',
                'HOAN_MOT_PHAN',
                'DA_HOAN'
            )
              AND hd.ngay_lap >= :fromDate
              AND hd.ngay_lap < :toDate
              AND kv.ma_khu_vuc IN (:areaIds)

            GROUP BY
                kv.ma_khu_vuc,
                kv.ten_khu_vuc,
                ch.ma_cua_hang,
                ch.ten_cua_hang

            ORDER BY tongDoanhThu DESC
            """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("fromDate", fromDate)
                .addValue("toDate", toDate)
                .addValue("areaIds", areaIds);

        return jdbcTemplate.queryForList(sql, params);
    }
}
