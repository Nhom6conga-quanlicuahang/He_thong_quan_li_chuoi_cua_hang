package com.nhom6conga.foodchain.modules.store.repository;

import com.nhom6conga.foodchain.modules.store.dto.SanPhamBanHangResponse;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class PhanTichSanPhamRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public PhanTichSanPhamRepository(
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Lấy danh sách cửa hàng được phân quyền cho tài khoản
    public List<Long> layPhamViCuaHang(String tenDangNhap) {

        String sql = """
                SELECT DISTINCT tv.ma_pham_vi
                FROM tai_khoan tk
                JOIN tai_khoan_vai_tro tv
                    ON tk.ma_tai_khoan = tv.ma_tai_khoan
                JOIN vai_tro vt
                    ON tv.ma_vai_tro = vt.ma_vai_tro
                WHERE tk.ten_dang_nhap = :tenDangNhap
                  AND vt.ma_vai_tro_code = 'STORE_MANAGER'
                  AND vt.trang_thai = 'HOAT_DONG'
                  AND tv.pham_vi_loai = 'CUA_HANG'
                """;

        return jdbcTemplate.query(
                sql,
                new MapSqlParameterSource("tenDangNhap", tenDangNhap),
                (rs, rowNum) -> rs.getLong("ma_pham_vi")
        );
    }

    // Thống kê sản phẩm bán tại một cửa hàng trong khoảng thời gian
    public List<SanPhamBanHangResponse> layThongKeSanPham(
            Long maCuaHang,
            LocalDateTime tuNgay,
            LocalDateTime denNgay
    ) {

        String sql = """
                SELECT
                    sp.ma_san_pham,
                    sp.ma_san_pham_code,
                    sp.ten_san_pham,

                    COALESCE(ban.so_luong_ban, 0) AS so_luong_ban,

                    COALESCE(tra.so_luong_tra, 0) AS so_luong_tra,

                    GREATEST(
                        COALESCE(ban.so_luong_ban, 0)
                        - COALESCE(tra.so_luong_tra, 0),
                        0
                    ) AS so_luong_ban_thuan

                FROM san_pham sp

                LEFT JOIN (
                    SELECT
                        cthd.ma_san_pham,
                        SUM(cthd.so_luong) AS so_luong_ban

                    FROM ct_hoa_don cthd

                    JOIN hoa_don hd
                        ON cthd.ma_hoa_don = hd.ma_hoa_don

                    WHERE hd.ma_cua_hang = :maCuaHang
                      AND hd.ngay_lap >= :tuNgay
                      AND hd.ngay_lap < :denNgay
                      AND hd.trang_thai IN (
                          'DA_THANH_TOAN',
                          'HOAN_MOT_PHAN',
                          'DA_HOAN'
                      )
                      AND EXISTS (
                          SELECT 1
                          FROM thanh_toan tt
                          WHERE tt.ma_hoa_don = hd.ma_hoa_don
                            AND tt.trang_thai = 'DA_THANH_TOAN'
                      )

                    GROUP BY cthd.ma_san_pham
                ) ban
                    ON sp.ma_san_pham = ban.ma_san_pham

                LEFT JOIN (
                    SELECT
                        cthd.ma_san_pham,
                        SUM(ctth.so_luong_tra) AS so_luong_tra

                    FROM ct_tra_hang ctth

                    JOIN phieu_tra_hang pth
                        ON ctth.ma_tra_hang = pth.ma_tra_hang

                    JOIN ct_hoa_don cthd
                        ON ctth.ma_ct_hoa_don = cthd.ma_ct_hoa_don

                    JOIN hoa_don hd
                        ON cthd.ma_hoa_don = hd.ma_hoa_don

                    WHERE pth.ma_cua_hang = :maCuaHang
                      AND hd.ma_cua_hang = :maCuaHang
                      AND pth.ngay_tra >= :tuNgay
                      AND pth.ngay_tra < :denNgay
                      AND hd.ngay_lap >= :tuNgay
                      AND hd.ngay_lap < :denNgay
                      AND pth.trang_thai IN (
                          'DA_DUYET',
                          'DA_HOAN_TIEN'
                      )

                    GROUP BY cthd.ma_san_pham
                ) tra
                    ON sp.ma_san_pham = tra.ma_san_pham

                WHERE sp.trang_thai = 'DANG_KINH_DOANH'

                ORDER BY so_luong_ban_thuan DESC
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("maCuaHang", maCuaHang)
                .addValue("tuNgay", tuNgay)
                .addValue("denNgay", denNgay);

        return jdbcTemplate.query(
                sql,
                params,
                (rs, rowNum) -> new SanPhamBanHangResponse(
                        rs.getLong("ma_san_pham"),
                        rs.getString("ma_san_pham_code"),
                        rs.getString("ten_san_pham"),
                        rs.getBigDecimal("so_luong_ban"),
                        rs.getBigDecimal("so_luong_tra"),
                        rs.getBigDecimal("so_luong_ban_thuan")
                )
        );
    }
}