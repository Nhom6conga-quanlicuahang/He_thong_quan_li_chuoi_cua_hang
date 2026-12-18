package com.nhom6conga.foodchain.modules.store.repository;

import com.nhom6conga.foodchain.modules.store.dto.NhanVienResponse;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class NhanVienStoreRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public NhanVienStoreRepository(
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Lấy danh sách cửa hàng mà tài khoản có quyền STORE_MANAGER quản lý.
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
                Map.of("tenDangNhap", tenDangNhap),
                Long.class
        );
    }

    // Kiểm tra mã nhân viên đã tồn tại hay chưa.
    public boolean tonTaiMaNhanVien(String maNhanVienCode) {

        String sql = """
                SELECT COUNT(*)
                FROM nhan_vien
                WHERE ma_nhan_vien_code = :maNhanVienCode
                """;

        Integer count = jdbcTemplate.queryForObject(
                sql,
                Map.of("maNhanVienCode", maNhanVienCode),
                Integer.class
        );

        return count != null && count > 0;
    }

    // Kiểm tra mã nhân viên đã tồn tại ở hồ sơ khác hay chưa.
    public boolean tonTaiMaNhanVienKhac(
            String maNhanVienCode,
            Long maNhanVien) {

        String sql = """
                SELECT COUNT(*)
                FROM nhan_vien
                WHERE ma_nhan_vien_code = :maNhanVienCode
                  AND ma_nhan_vien <> :maNhanVien
                """;

        Integer count = jdbcTemplate.queryForObject(
                sql,
                Map.of(
                        "maNhanVienCode", maNhanVienCode,
                        "maNhanVien", maNhanVien
                ),
                Integer.class
        );

        return count != null && count > 0;
    }

    // Xem danh sách nhân viên thuộc một cửa hàng.
    public List<NhanVienResponse> timDanhSach(
            Long maCuaHang,
            String tuKhoa) {

        String sql = """
                SELECT
                    ma_nhan_vien,
                    ma_cua_hang,
                    ma_nhan_vien_code,
                    ho_ten,
                    ngay_sinh,
                    gioi_tinh,
                    so_dien_thoai,
                    email,
                    dia_chi,
                    ngay_vao_lam,
                    trang_thai
                FROM nhan_vien
                WHERE ma_cua_hang = :maCuaHang
                  AND (
                    :tuKhoa IS NULL
                    OR ma_nhan_vien_code LIKE :tuKhoa
                    OR ho_ten LIKE :tuKhoa
                  )
                ORDER BY ho_ten ASC, ma_nhan_vien ASC
                """;

        String tuKhoaTimKiem =
                tuKhoa == null || tuKhoa.isBlank()
                        ? null
                        : "%" + tuKhoa.trim() + "%";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("maCuaHang", maCuaHang)
                .addValue("tuKhoa", tuKhoaTimKiem);

        return jdbcTemplate.query(sql, params, this::mapNhanVien);
    }

    // Xem chi tiết một nhân viên thuộc cửa hàng.
    public Optional<NhanVienResponse> timTheoMa(
            Long maNhanVien,
            Long maCuaHang) {

        String sql = """
                SELECT
                    ma_nhan_vien,
                    ma_cua_hang,
                    ma_nhan_vien_code,
                    ho_ten,
                    ngay_sinh,
                    gioi_tinh,
                    so_dien_thoai,
                    email,
                    dia_chi,
                    ngay_vao_lam,
                    trang_thai
                FROM nhan_vien
                WHERE ma_nhan_vien = :maNhanVien
                  AND ma_cua_hang = :maCuaHang
                """;

        List<NhanVienResponse> result = jdbcTemplate.query(
                sql,
                Map.of(
                        "maNhanVien", maNhanVien,
                        "maCuaHang", maCuaHang
                ),
                this::mapNhanVien
        );

        return result.stream().findFirst();
    }

    // Thêm nhân viên mới.
    public Long themNhanVien(
            Long maCuaHang,
            String maNhanVienCode,
            String hoTen,
            java.time.LocalDate ngaySinh,
            String gioiTinh,
            String soDienThoai,
            String email,
            String diaChi,
            java.time.LocalDate ngayVaoLam) {

        String sql = """
                INSERT INTO nhan_vien (
                    ma_cua_hang,
                    ma_nhan_vien_code,
                    ho_ten,
                    ngay_sinh,
                    gioi_tinh,
                    so_dien_thoai,
                    email,
                    dia_chi,
                    ngay_vao_lam,
                    trang_thai
                )
                VALUES (
                    :maCuaHang,
                    :maNhanVienCode,
                    :hoTen,
                    :ngaySinh,
                    :gioiTinh,
                    :soDienThoai,
                    :email,
                    :diaChi,
                    :ngayVaoLam,
                    'DANG_LAM'
                )
                """;

        MapSqlParameterSource params = taoThamSo(
                maCuaHang,
                maNhanVienCode,
                hoTen,
                ngaySinh,
                gioiTinh,
                soDienThoai,
                email,
                diaChi,
                ngayVaoLam
        );

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(sql, params, keyHolder, new String[]{"ma_nhan_vien"});

        if (keyHolder.getKey() == null) {
            throw new IllegalStateException(
                    "Không lấy được mã nhân viên vừa tạo."
            );
        }

        return keyHolder.getKey().longValue();
    }

    // Cập nhật thông tin nhân viên.
    public int capNhatNhanVien(
            Long maNhanVien,
            Long maCuaHang,
            String maNhanVienCode,
            String hoTen,
            java.time.LocalDate ngaySinh,
            String gioiTinh,
            String soDienThoai,
            String email,
            String diaChi,
            java.time.LocalDate ngayVaoLam) {

        String sql = """
                UPDATE nhan_vien
                SET
                    ma_nhan_vien_code = :maNhanVienCode,
                    ho_ten = :hoTen,
                    ngay_sinh = :ngaySinh,
                    gioi_tinh = :gioiTinh,
                    so_dien_thoai = :soDienThoai,
                    email = :email,
                    dia_chi = :diaChi,
                    ngay_vao_lam = :ngayVaoLam
                WHERE ma_nhan_vien = :maNhanVien
                  AND ma_cua_hang = :maCuaHang
                """;

        MapSqlParameterSource params = taoThamSo(
                maCuaHang,
                maNhanVienCode,
                hoTen,
                ngaySinh,
                gioiTinh,
                soDienThoai,
                email,
                diaChi,
                ngayVaoLam
        );

        params.addValue("maNhanVien", maNhanVien);

        return jdbcTemplate.update(sql, params);
    }

    // Cập nhật trạng thái làm việc.
    public int capNhatTrangThai(
            Long maNhanVien,
            Long maCuaHang,
            String trangThai) {

        String sql = """
                UPDATE nhan_vien
                SET trang_thai = :trangThai
                WHERE ma_nhan_vien = :maNhanVien
                  AND ma_cua_hang = :maCuaHang
                """;

        return jdbcTemplate.update(
                sql,
                Map.of(
                        "maNhanVien", maNhanVien,
                        "maCuaHang", maCuaHang,
                        "trangThai", trangThai
                )
        );
    }

    private MapSqlParameterSource taoThamSo(
            Long maCuaHang,
            String maNhanVienCode,
            String hoTen,
            java.time.LocalDate ngaySinh,
            String gioiTinh,
            String soDienThoai,
            String email,
            String diaChi,
            java.time.LocalDate ngayVaoLam) {

        return new MapSqlParameterSource()
                .addValue("maCuaHang", maCuaHang)
                .addValue("maNhanVienCode", maNhanVienCode)
                .addValue("hoTen", hoTen)
                .addValue("ngaySinh", ngaySinh)
                .addValue("gioiTinh", gioiTinh)
                .addValue("soDienThoai", soDienThoai)
                .addValue("email", email)
                .addValue("diaChi", diaChi)
                .addValue("ngayVaoLam", ngayVaoLam);
    }

    private NhanVienResponse mapNhanVien(
            ResultSet rs,
            int rowNum) throws SQLException {

        return new NhanVienResponse(
                rs.getLong("ma_nhan_vien"),
                rs.getLong("ma_cua_hang"),
                rs.getString("ma_nhan_vien_code"),
                rs.getString("ho_ten"),
                layNgay(rs, "ngay_sinh"),
                rs.getString("gioi_tinh"),
                rs.getString("so_dien_thoai"),
                rs.getString("email"),
                rs.getString("dia_chi"),
                layNgay(rs, "ngay_vao_lam"),
                rs.getString("trang_thai")
        );
    }

    private java.time.LocalDate layNgay(
            ResultSet rs,
            String column) throws SQLException {

        Date date = rs.getDate(column);

        return date == null ? null : date.toLocalDate();
    }
}