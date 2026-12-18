package com.nhom6conga.foodchain.modules.store.repository;

import com.nhom6conga.foodchain.modules.store.dto.DeXuatVanHanhResponse;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class DeXuatVanHanhRepository {

    private static final String LOAI_DE_XUAT = "VAN_HANH";
    private static final String BANG_THAM_CHIEU = "cua_hang";

    private final NamedParameterJdbcTemplate jdbc;

    public DeXuatVanHanhRepository(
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

    // Lấy phạm vi cửa hàng được cấp cho tài khoản.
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

    // Tạo đề xuất mới.
    public Long taoDeXuat(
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
                    "Không lấy được mã đề xuất vừa tạo."
            );
        }

        return key.longValue();
    }

    // Xem danh sách đề xuất thuộc cửa hàng.
    public List<DeXuatVanHanhResponse> danhSach(
            Long maCuaHang) {

        String sql = """
                SELECT
                    dx.ma_de_xuat,
                    dx.loai_de_xuat,
                    ch.ma_cua_hang,
                    ch.ma_cua_hang_code,
                    ch.ten_cua_hang,
                    dx.ma_nguoi_de_xuat,
                    ngd.ten_dang_nhap AS nguoi_de_xuat,
                    dx.ma_nguoi_phe_duyet,
                    ngp.ten_dang_nhap AS nguoi_phe_duyet,
                    dx.noi_dung,
                    dx.trang_thai,
                    dx.tao_luc,
                    dx.xu_ly_luc
                FROM de_xuat_phe_duyet dx
                JOIN cua_hang ch
                    ON dx.ma_ban_ghi = ch.ma_cua_hang
                JOIN tai_khoan ngd
                    ON dx.ma_nguoi_de_xuat = ngd.ma_tai_khoan
                LEFT JOIN tai_khoan ngp
                    ON dx.ma_nguoi_phe_duyet = ngp.ma_tai_khoan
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

    // Tìm một đề xuất thuộc cửa hàng.
    public Optional<DeXuatVanHanhResponse> timTheoMa(
            Long maDeXuat,
            Long maCuaHang) {

        String sql = """
                SELECT
                    dx.ma_de_xuat,
                    dx.loai_de_xuat,
                    ch.ma_cua_hang,
                    ch.ma_cua_hang_code,
                    ch.ten_cua_hang,
                    dx.ma_nguoi_de_xuat,
                    ngd.ten_dang_nhap AS nguoi_de_xuat,
                    dx.ma_nguoi_phe_duyet,
                    ngp.ten_dang_nhap AS nguoi_phe_duyet,
                    dx.noi_dung,
                    dx.trang_thai,
                    dx.tao_luc,
                    dx.xu_ly_luc
                FROM de_xuat_phe_duyet dx
                JOIN cua_hang ch
                    ON dx.ma_ban_ghi = ch.ma_cua_hang
                JOIN tai_khoan ngd
                    ON dx.ma_nguoi_de_xuat = ngd.ma_tai_khoan
                LEFT JOIN tai_khoan ngp
                    ON dx.ma_nguoi_phe_duyet = ngp.ma_tai_khoan
                WHERE dx.ma_de_xuat = :maDeXuat
                  AND dx.loai_de_xuat = :loaiDeXuat
                  AND dx.bang_tham_chieu = :bangThamChieu
                  AND dx.ma_ban_ghi = :maCuaHang
                """;

        List<DeXuatVanHanhResponse> results = jdbc.query(
                sql,
                thamSoCuaHang(maCuaHang)
                        .addValue("maDeXuat", maDeXuat),
                this::mapResponse
        );

        return results.stream().findFirst();
    }

    // Chỉ người gửi mới được hủy đề xuất đang chờ duyệt.
    public int huyDeXuat(
            Long maDeXuat,
            Long maCuaHang,
            Long maTaiKhoan) {

        String sql = """
                UPDATE de_xuat_phe_duyet
                SET trang_thai = 'HUY',
                    xu_ly_luc = NOW()
                WHERE ma_de_xuat = :maDeXuat
                  AND loai_de_xuat = :loaiDeXuat
                  AND bang_tham_chieu = :bangThamChieu
                  AND ma_ban_ghi = :maCuaHang
                  AND ma_nguoi_de_xuat = :maTaiKhoan
                  AND trang_thai = 'CHO_DUYET'
                """;

        MapSqlParameterSource params =
                thamSoCuaHang(maCuaHang)
                        .addValue("maDeXuat", maDeXuat)
                        .addValue("maTaiKhoan", maTaiKhoan);

        return jdbc.update(sql, params);
    }

    private MapSqlParameterSource thamSoCuaHang(
            Long maCuaHang) {

        return new MapSqlParameterSource()
                .addValue("maCuaHang", maCuaHang)
                .addValue("loaiDeXuat", LOAI_DE_XUAT)
                .addValue("bangThamChieu", BANG_THAM_CHIEU);
    }

    private DeXuatVanHanhResponse mapResponse(
            java.sql.ResultSet rs,
            int rowNum) throws java.sql.SQLException {

        Timestamp taoLuc = rs.getTimestamp("tao_luc");
        Timestamp xuLyLuc = rs.getTimestamp("xu_ly_luc");

        long maNguoiPheDuyetValue =
                rs.getLong("ma_nguoi_phe_duyet");

        Long maNguoiPheDuyet = rs.wasNull()
                ? null
                : maNguoiPheDuyetValue;

        return new DeXuatVanHanhResponse(
                rs.getLong("ma_de_xuat"),
                rs.getString("loai_de_xuat"),
                rs.getLong("ma_cua_hang"),
                rs.getString("ma_cua_hang_code"),
                rs.getString("ten_cua_hang"),
                rs.getLong("ma_nguoi_de_xuat"),
                rs.getString("nguoi_de_xuat"),
                maNguoiPheDuyet,
                rs.getString("nguoi_phe_duyet"),
                rs.getString("noi_dung"),
                rs.getString("trang_thai"),
                taoLuc == null ? null : taoLuc.toLocalDateTime(),
                xuLyLuc == null ? null : xuLyLuc.toLocalDateTime()
        );
    }
}