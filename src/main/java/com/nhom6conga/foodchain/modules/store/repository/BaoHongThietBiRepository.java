
package com.nhom6conga.foodchain.modules.store.repository;

import com.nhom6conga.foodchain.modules.store.dto.BaoHongThietBiResponse;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class BaoHongThietBiRepository {

    private static final String LOAI_DE_XUAT = "BAO_HONG_THIET_BI";
    private static final String BANG_THAM_CHIEU = "cua_hang";

    private final NamedParameterJdbcTemplate jdbc;

    public BaoHongThietBiRepository(
            NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record CuaHangScope(
            Long maTaiKhoan,
            Long maCuaHang,
            String maCuaHangCode,
            String tenCuaHang
    ) {
    }

    public List<CuaHangScope> layPhamViCuaHang(String tenDangNhap) {

        String sql = """
                SELECT DISTINCT
                    tk.ma_tai_khoan,
                    ch.ma_cua_hang,
                    ch.ma_cua_hang_code,
                    ch.ten_cua_hang
                FROM tai_khoan tk
                JOIN tai_khoan_vai_tro tkv
                    ON tk.ma_tai_khoan = tkv.ma_tai_khoan
                JOIN vai_tro vt
                    ON tkv.ma_vai_tro = vt.ma_vai_tro
                JOIN cua_hang ch
                    ON ch.ma_cua_hang = tkv.ma_pham_vi
                WHERE tk.ten_dang_nhap = :tenDangNhap
                  AND tk.trang_thai = 'HOAT_DONG'
                  AND vt.ma_vai_tro_code = 'STORE_MANAGER'
                  AND vt.trang_thai = 'HOAT_DONG'
                  AND tkv.pham_vi_loai = 'CUA_HANG'
                  AND ch.trang_thai = 'HOAT_DONG'
                """;

        return jdbc.query(
                sql,
                new MapSqlParameterSource(
                        "tenDangNhap", tenDangNhap
                ),
                (rs, rowNum) -> new CuaHangScope(
                        rs.getLong("ma_tai_khoan"),
                        rs.getLong("ma_cua_hang"),
                        rs.getString("ma_cua_hang_code"),
                        rs.getString("ten_cua_hang")
                )
        );
    }

    public Long taoBaoHong(
            Long maCuaHang,
            Long maTaiKhoan,
            String noiDung) {

        String sql = """
                INSERT INTO de_xuat_phe_duyet (
                    loai_de_xuat,
                    bang_tham_chieu,
                    ma_ban_ghi,
                    ma_nguoi_de_xuat,
                    noi_dung,
                    trang_thai,
                    tao_luc
                )
                VALUES (
                    :loaiDeXuat,
                    :bangThamChieu,
                    :maCuaHang,
                    :maTaiKhoan,
                    :noiDung,
                    'CHO_DUYET',
                    NOW()
                )
                """;

        MapSqlParameterSource params =
                new MapSqlParameterSource()
                        .addValue("loaiDeXuat", LOAI_DE_XUAT)
                        .addValue("bangThamChieu", BANG_THAM_CHIEU)
                        .addValue("maCuaHang", maCuaHang)
                        .addValue("maTaiKhoan", maTaiKhoan)
                        .addValue("noiDung", noiDung);

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(
                sql,
                params,
                keyHolder,
                new String[]{"ma_de_xuat"}
        );

        Number key = keyHolder.getKey();

        if (key == null) {
            throw new IllegalStateException(
                    "Không lấy được mã báo hỏng vừa tạo."
            );
        }

        return key.longValue();
    }

    public List<BaoHongThietBiResponse> danhSach(Long maCuaHang) {

        String sql = """
                SELECT
                    dx.ma_de_xuat,
                    ch.ma_cua_hang,
                    ch.ma_cua_hang_code,
                    ch.ten_cua_hang,
                    dx.ma_nguoi_de_xuat,
                    ngd.ten_dang_nhap AS nguoi_bao_hong,
                    dx.noi_dung,
                    dx.trang_thai,
                    dx.tao_luc,
                    dx.xu_ly_luc
                FROM de_xuat_phe_duyet dx
                JOIN cua_hang ch
                    ON dx.ma_ban_ghi = ch.ma_cua_hang
                JOIN tai_khoan ngd
                    ON dx.ma_nguoi_de_xuat = ngd.ma_tai_khoan
                WHERE dx.loai_de_xuat = :loaiDeXuat
                  AND dx.bang_tham_chieu = :bangThamChieu
                  AND dx.ma_ban_ghi = :maCuaHang
                ORDER BY dx.tao_luc DESC, dx.ma_de_xuat DESC
                """;

        return jdbc.query(
                sql,
                thamSoCuaHang(maCuaHang),
                this::mapResponse
        );
    }

    public Optional<BaoHongThietBiResponse> timTheoMa(
            Long maBaoHong,
            Long maCuaHang) {

        String sql = """
                SELECT
                    dx.ma_de_xuat,
                    ch.ma_cua_hang,
                    ch.ma_cua_hang_code,
                    ch.ten_cua_hang,
                    dx.ma_nguoi_de_xuat,
                    ngd.ten_dang_nhap AS nguoi_bao_hong,
                    dx.noi_dung,
                    dx.trang_thai,
                    dx.tao_luc,
                    dx.xu_ly_luc
                FROM de_xuat_phe_duyet dx
                JOIN cua_hang ch
                    ON dx.ma_ban_ghi = ch.ma_cua_hang
                JOIN tai_khoan ngd
                    ON dx.ma_nguoi_de_xuat = ngd.ma_tai_khoan
                WHERE dx.ma_de_xuat = :maBaoHong
                  AND dx.loai_de_xuat = :loaiDeXuat
                  AND dx.bang_tham_chieu = :bangThamChieu
                  AND dx.ma_ban_ghi = :maCuaHang
                """;

        List<BaoHongThietBiResponse> results = jdbc.query(
                sql,
                thamSoCuaHang(maCuaHang)
                        .addValue("maBaoHong", maBaoHong),
                this::mapResponse
        );

        return results.stream().findFirst();
    }

    public int huyBaoHong(
            Long maBaoHong,
            Long maCuaHang,
            Long maTaiKhoan) {

        String sql = """
                UPDATE de_xuat_phe_duyet
                SET trang_thai = 'HUY',
                    xu_ly_luc = NOW()
                WHERE ma_de_xuat = :maBaoHong
                  AND loai_de_xuat = :loaiDeXuat
                  AND bang_tham_chieu = :bangThamChieu
                  AND ma_ban_ghi = :maCuaHang
                  AND ma_nguoi_de_xuat = :maTaiKhoan
                  AND trang_thai = 'CHO_DUYET'
                """;

        return jdbc.update(
                sql,
                thamSoCuaHang(maCuaHang)
                        .addValue("maBaoHong", maBaoHong)
                        .addValue("maTaiKhoan", maTaiKhoan)
        );
    }

    private MapSqlParameterSource thamSoCuaHang(
            Long maCuaHang) {

        return new MapSqlParameterSource()
                .addValue("maCuaHang", maCuaHang)
                .addValue("loaiDeXuat", LOAI_DE_XUAT)
                .addValue("bangThamChieu", BANG_THAM_CHIEU);
    }

    private BaoHongThietBiResponse mapResponse(
            java.sql.ResultSet rs,
            int rowNum) throws java.sql.SQLException {

        String noiDung = rs.getString("noi_dung");

        Timestamp taoLuc = rs.getTimestamp("tao_luc");
        Timestamp xuLyLuc = rs.getTimestamp("xu_ly_luc");

        return new BaoHongThietBiResponse(
                rs.getLong("ma_de_xuat"),
                rs.getLong("ma_cua_hang"),
                rs.getString("ma_cua_hang_code"),
                rs.getString("ten_cua_hang"),
                rs.getLong("ma_nguoi_de_xuat"),
                rs.getString("nguoi_bao_hong"),
                layGiaTri(noiDung, "Tên thiết bị"),
                layGiaTri(noiDung, "Vị trí"),
                layGiaTri(noiDung, "Mức độ"),
                layGiaTri(noiDung, "Mô tả"),
                layGiaTri(noiDung, "Ghi chú"),
                rs.getString("trang_thai"),
                taoLuc == null ? null : taoLuc.toLocalDateTime(),
                xuLyLuc == null ? null : xuLyLuc.toLocalDateTime()
        );
    }

    private String layGiaTri(String noiDung, String nhan) {

        if (noiDung == null) {
            return null;
        }

        String tienTo = nhan + ": ";

        for (String dong : noiDung.split("\\R")) {
            if (dong.startsWith(tienTo)) {
                return dong.substring(tienTo.length());
            }
        }

        return "";
    }
}
