
package com.nhom6conga.foodchain.modules.store.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class DoanhThuRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public DoanhThuRepository(
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Lấy mã cửa hàng được phân quyền cho tài khoản
    public List<Long> layPhamViCuaHang(String tenDangNhap) {

        String sql = """
                SELECT DISTINCT tv.ma_pham_vi
                FROM tai_khoan tk
                JOIN tai_khoan_vai_tro tv
                    ON tv.ma_tai_khoan = tk.ma_tai_khoan
                JOIN vai_tro vt
                    ON vt.ma_vai_tro = tv.ma_vai_tro
                WHERE tk.ten_dang_nhap = :tenDangNhap
                  AND vt.ma_vai_tro_code = 'STORE_MANAGER'
                  AND vt.trang_thai = 'HOAT_DONG'
                  AND tv.pham_vi_loai = 'CUA_HANG'
                """;

        return jdbcTemplate.queryForList(
                sql,
                new MapSqlParameterSource(
                        "tenDangNhap", tenDangNhap),
                Long.class
        );
    }

    // Đếm số hóa đơn đã thanh toán
    public long tinhSoHoaDon(
            Long maCuaHang,
            LocalDateTime tuNgay,
            LocalDateTime denNgay) {

        String sql = """
                SELECT COUNT(DISTINCT hd.ma_hoa_don)
                FROM hoa_don hd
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
                """;

        Long ketQua = jdbcTemplate.queryForObject(
                sql,
                taoThamSo(maCuaHang, tuNgay, denNgay),
                Long.class
        );

        return ketQua == null ? 0L : ketQua;
    }

    // Tổng tiền hàng sau khi giảm giá
    public BigDecimal tinhTongTienHangSauGiam(
            Long maCuaHang,
            LocalDateTime tuNgay,
            LocalDateTime denNgay) {

        String sql = """
                SELECT COALESCE(
                    SUM(hd.tong_tien_hang - hd.tien_giam),
                    0
                )
                FROM hoa_don hd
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
                """;

        return laySoTien(
                sql, maCuaHang, tuNgay, denNgay);
    }

    // Tổng giá trị hàng trả đã được duyệt
    public BigDecimal tinhTongTienHangTraDaDuyet(
            Long maCuaHang,
            LocalDateTime tuNgay,
            LocalDateTime denNgay) {

        String sql = """
                SELECT COALESCE(SUM(pth.tong_tien_hoan), 0)
                FROM phieu_tra_hang pth
                WHERE pth.ma_cua_hang = :maCuaHang
                  AND pth.ngay_tra >= :tuNgay
                  AND pth.ngay_tra < :denNgay
                  AND pth.trang_thai IN (
                      'DA_DUYET',
                      'DA_HOAN_TIEN'
                  )
                """;

        return laySoTien(
                sql, maCuaHang, tuNgay, denNgay);
    }

    // Tổng tiền thanh toán thành công
    public BigDecimal tinhTongTienDaThu(
            Long maCuaHang,
            LocalDateTime tuNgay,
            LocalDateTime denNgay) {

        String sql = """
                SELECT COALESCE(SUM(tt.so_tien), 0)
                FROM thanh_toan tt
                JOIN hoa_don hd
                    ON hd.ma_hoa_don = tt.ma_hoa_don
                WHERE hd.ma_cua_hang = :maCuaHang
                  AND tt.xac_nhan_luc >= :tuNgay
                  AND tt.xac_nhan_luc < :denNgay
                  AND tt.trang_thai = 'DA_THANH_TOAN'
                """;

        return laySoTien(
                sql, maCuaHang, tuNgay, denNgay);
    }

    // Tổng tiền hoàn thành công
    public BigDecimal tinhTongTienDaHoan(
            Long maCuaHang,
            LocalDateTime tuNgay,
            LocalDateTime denNgay) {

        String sql = """
                SELECT COALESCE(SUM(pht.so_tien), 0)
                FROM phieu_hoan_tien pht
                JOIN phieu_tra_hang pth
                    ON pth.ma_tra_hang = pht.ma_tra_hang
                WHERE pth.ma_cua_hang = :maCuaHang
                  AND pht.ngay_hoan >= :tuNgay
                  AND pht.ngay_hoan < :denNgay
                  AND pht.trang_thai = 'DA_HOAN'
                """;

        return laySoTien(
                sql, maCuaHang, tuNgay, denNgay);
    }

    private BigDecimal laySoTien(
            String sql,
            Long maCuaHang,
            LocalDateTime tuNgay,
            LocalDateTime denNgay) {

        BigDecimal ketQua = jdbcTemplate.queryForObject(
                sql,
                taoThamSo(maCuaHang, tuNgay, denNgay),
                BigDecimal.class
        );

        return Optional.ofNullable(ketQua)
                .orElse(BigDecimal.ZERO);
    }

    private MapSqlParameterSource taoThamSo(
            Long maCuaHang,
            LocalDateTime tuNgay,
            LocalDateTime denNgay) {

        return new MapSqlParameterSource()
                .addValue("maCuaHang", maCuaHang)
                .addValue("tuNgay", tuNgay)
                .addValue("denNgay", denNgay);
    }
}
