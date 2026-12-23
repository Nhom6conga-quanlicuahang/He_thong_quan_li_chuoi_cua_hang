package com.nhom6conga.foodchain.modules.store.repository;

import com.nhom6conga.foodchain.modules.store.dto.*;
import org.springframework.jdbc.core.namedparam.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class CaLamViecRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public CaLamViecRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Long> layPhamViCuaHang(String username) {
        String sql = """
            SELECT DISTINCT tv.ma_pham_vi
            FROM tai_khoan tk
            JOIN tai_khoan_vai_tro tv
                ON tv.ma_tai_khoan = tk.ma_tai_khoan
            JOIN vai_tro vt
                ON vt.ma_vai_tro = tv.ma_vai_tro
            JOIN cua_hang ch
                ON ch.ma_cua_hang = tv.ma_pham_vi
            WHERE tk.ten_dang_nhap = :username
              AND vt.ma_vai_tro_code = 'STORE_MANAGER'
              AND vt.trang_thai = 'HOAT_DONG'
              AND tv.pham_vi_loai = 'CUA_HANG'
              AND ch.trang_thai = 'HOAT_DONG'
            """;

        return jdbc.query(
                sql,
                new MapSqlParameterSource("username", username),
                (rs, i) -> rs.getLong("ma_pham_vi")
        );
    }

    public Long layMaTaiKhoan(String username) {
        String sql = """
            SELECT ma_tai_khoan
            FROM tai_khoan
            WHERE ten_dang_nhap = :username
            """;

        return jdbc.queryForObject(
                sql,
                new MapSqlParameterSource("username", username),
                Long.class
        );
    }

    public List<CaLamViecResponse> danhSachCa(Long maCuaHang) {
        String sql = """
            SELECT *
            FROM ca_lam_viec
            WHERE ma_cua_hang = :maCuaHang
            ORDER BY gio_bat_dau
            """;

        return jdbc.query(
                sql,
                new MapSqlParameterSource("maCuaHang", maCuaHang),
                (rs, i) -> new CaLamViecResponse(
                        rs.getLong("ma_ca"),
                        rs.getLong("ma_cua_hang"),
                        rs.getString("ten_ca"),
                        rs.getTime("gio_bat_dau").toLocalTime(),
                        rs.getTime("gio_ket_thuc").toLocalTime(),
                        rs.getString("trang_thai")
                )
        );
    }

    public List<NhanVienPhanCaOption> danhSachNhanVienPhanCa(Long maCuaHang) {
        String sql = """
            SELECT ma_nhan_vien, ma_nhan_vien_code, ho_ten
            FROM nhan_vien
            WHERE ma_cua_hang = :maCuaHang AND trang_thai = 'DANG_LAM'
            ORDER BY ho_ten, ma_nhan_vien_code
            """;
        return jdbc.query(sql, new MapSqlParameterSource("maCuaHang", maCuaHang),
                (rs, i) -> new NhanVienPhanCaOption(rs.getLong("ma_nhan_vien"),
                        rs.getString("ma_nhan_vien_code"), rs.getString("ho_ten")));
    }

    public Optional<CaLamViecResponse> timCa(
            Long maCa, Long maCuaHang) {

        String sql = """
            SELECT *
            FROM ca_lam_viec
            WHERE ma_ca = :maCa
              AND ma_cua_hang = :maCuaHang
            """;

        var params = new MapSqlParameterSource()
                .addValue("maCa", maCa)
                .addValue("maCuaHang", maCuaHang);

        List<CaLamViecResponse> result = jdbc.query(
                sql, params,
                (rs, i) -> new CaLamViecResponse(
                        rs.getLong("ma_ca"),
                        rs.getLong("ma_cua_hang"),
                        rs.getString("ten_ca"),
                        rs.getTime("gio_bat_dau").toLocalTime(),
                        rs.getTime("gio_ket_thuc").toLocalTime(),
                        rs.getString("trang_thai")
                )
        );

        return result.stream().findFirst();
    }

    public int themCa(Long maCuaHang, CaLamViecRequest request) {
        String sql = """
            INSERT INTO ca_lam_viec (
                ma_cua_hang, ten_ca,
                gio_bat_dau, gio_ket_thuc, trang_thai
            )
            VALUES (
                :maCuaHang, :tenCa,
                :gioBatDau, :gioKetThuc, 'HOAT_DONG'
            )
            """;

        return jdbc.update(sql, taoThamSo(maCuaHang, request));
    }

    public int capNhatCa(
            Long maCa, Long maCuaHang,
            CaLamViecRequest request) {

        String sql = """
            UPDATE ca_lam_viec
            SET ten_ca = :tenCa,
                gio_bat_dau = :gioBatDau,
                gio_ket_thuc = :gioKetThuc
            WHERE ma_ca = :maCa
              AND ma_cua_hang = :maCuaHang
            """;

        var params = taoThamSo(maCuaHang, request)
                .addValue("maCa", maCa);

        return jdbc.update(sql, params);
    }

    public int capNhatTrangThaiCa(
            Long maCa, Long maCuaHang, String trangThai) {

        String sql = """
            UPDATE ca_lam_viec
            SET trang_thai = :trangThai
            WHERE ma_ca = :maCa
              AND ma_cua_hang = :maCuaHang
            """;

        var params = new MapSqlParameterSource()
                .addValue("maCa", maCa)
                .addValue("maCuaHang", maCuaHang)
                .addValue("trangThai", trangThai);

        return jdbc.update(sql, params);
    }

    private MapSqlParameterSource taoThamSo(
            Long maCuaHang, CaLamViecRequest request) {

        return new MapSqlParameterSource()
                .addValue("maCuaHang", maCuaHang)
                .addValue("tenCa", request.tenCa())
                .addValue("gioBatDau", request.gioBatDau())
                .addValue("gioKetThuc", request.gioKetThuc());
    }

    public boolean nhanVienThuocCuaHang(
            Long maNhanVien, Long maCuaHang) {

        String sql = """
            SELECT COUNT(*)
            FROM nhan_vien
            WHERE ma_nhan_vien = :maNhanVien
              AND ma_cua_hang = :maCuaHang
              AND trang_thai = 'DANG_LAM'
            """;

        Integer count = jdbc.queryForObject(
                sql,
                new MapSqlParameterSource()
                        .addValue("maNhanVien", maNhanVien)
                        .addValue("maCuaHang", maCuaHang),
                Integer.class
        );

        return count != null && count > 0;
    }

    public boolean daPhanCa(
            Long maCa, Long maNhanVien,
            java.time.LocalDate ngayLam) {

        String sql = """
            SELECT COUNT(*)
            FROM ca_lam_thuc_te
            WHERE ma_ca = :maCa
              AND ma_nhan_vien = :maNhanVien
              AND ngay_lam = :ngayLam
            """;

        Integer count = jdbc.queryForObject(
                sql,
                new MapSqlParameterSource()
                        .addValue("maCa", maCa)
                        .addValue("maNhanVien", maNhanVien)
                        .addValue("ngayLam", ngayLam),
                Integer.class
        );

        return count != null && count > 0;
    }

    public int phanCa(PhanCaRequest request) {
        String sql = """
            INSERT INTO ca_lam_thuc_te (
                ma_ca, ma_nhan_vien, ngay_lam,
                tien_dau_ca, trang_thai
            )
            VALUES (
                :maCa, :maNhanVien, :ngayLam,
                :tienDauCa, 'DANG_MO'
            )
            """;

        var params = new MapSqlParameterSource()
                .addValue("maCa", request.maCa())
                .addValue("maNhanVien", request.maNhanVien())
                .addValue("ngayLam", request.ngayLam())
                .addValue("tienDauCa",
                        request.tienDauCa() == null
                                ? java.math.BigDecimal.ZERO
                                : request.tienDauCa());

        return jdbc.update(sql, params);
    }

    public List<CaLamThucTeResponse> danhSachPhanCa(
            Long maCuaHang, java.time.LocalDate tuNgay,
            java.time.LocalDate denNgay) {

        String sql = """
            SELECT ct.ma_ca_lam, ct.ma_ca,
                   clv.ten_ca, ct.ma_nhan_vien,
                   nv.ma_nhan_vien_code, nv.ho_ten,
                   ct.ngay_lam, ct.tien_dau_ca,
                   ct.tien_thuc_te, ct.tien_ky_vong,
                   ct.chenh_lech, ct.bat_dau_luc,
                   ct.ket_thuc_luc, ct.trang_thai, ct.cho_phep_cham_bu
            FROM ca_lam_thuc_te ct
            JOIN ca_lam_viec clv ON clv.ma_ca = ct.ma_ca
            JOIN nhan_vien nv ON nv.ma_nhan_vien = ct.ma_nhan_vien
            WHERE clv.ma_cua_hang = :maCuaHang
              AND ct.ngay_lam BETWEEN :tuNgay AND :denNgay
            ORDER BY ct.ngay_lam DESC, clv.gio_bat_dau
            """;

        var params = new MapSqlParameterSource()
                .addValue("maCuaHang", maCuaHang)
                .addValue("tuNgay", tuNgay)
                .addValue("denNgay", denNgay);

        return jdbc.query(sql, params, (rs, i) ->
                new CaLamThucTeResponse(
                        rs.getLong("ma_ca_lam"),
                        rs.getLong("ma_ca"),
                        rs.getString("ten_ca"),
                        rs.getLong("ma_nhan_vien"),
                        rs.getString("ma_nhan_vien_code"),
                        rs.getString("ho_ten"),
                        rs.getDate("ngay_lam").toLocalDate(),
                        rs.getBigDecimal("tien_dau_ca"),
                        rs.getBigDecimal("tien_thuc_te"),
                        rs.getBigDecimal("tien_ky_vong"),
                        rs.getBigDecimal("chenh_lech"),
                        rs.getTimestamp("bat_dau_luc") == null
                                ? null : rs.getTimestamp("bat_dau_luc").toLocalDateTime(),
                        rs.getTimestamp("ket_thuc_luc") == null
                                ? null : rs.getTimestamp("ket_thuc_luc").toLocalDateTime(),
                        rs.getString("trang_thai"), rs.getBoolean("cho_phep_cham_bu")
                )
        );
    }

    public Optional<CaLamThucTeResponse> timCaThucTe(
            Long maCaLam, Long maCuaHang) {

        return danhSachPhanCa(
                maCuaHang,
                java.time.LocalDate.of(1000, 1, 1),
                java.time.LocalDate.of(9999, 12, 31)
        ).stream()
         .filter(c -> c.maCaLam().equals(maCaLam))
         .findFirst();
    }

    public Optional<CaLamThucTeResponse> timCaCuaNhanVien(Long maCaLam, Long maNhanVien) {
        return danhSachCaCuaNhanVien(maNhanVien, java.time.LocalDate.of(1000,1,1), java.time.LocalDate.of(9999,12,31)).stream().filter(c -> c.maCaLam().equals(maCaLam)).findFirst();
    }

    public List<CaLamThucTeResponse> danhSachCaCuaNhanVien(Long maNhanVien, java.time.LocalDate tuNgay, java.time.LocalDate denNgay) {
        String sql = "SELECT ct.ma_ca_lam, ct.ma_ca, clv.ten_ca, ct.ma_nhan_vien, nv.ma_nhan_vien_code, nv.ho_ten, "
                + "ct.ngay_lam, ct.tien_dau_ca, ct.tien_thuc_te, ct.tien_ky_vong, ct.chenh_lech, "
                + "ct.bat_dau_luc, ct.ket_thuc_luc, ct.trang_thai, ct.cho_phep_cham_bu "
                + "FROM ca_lam_thuc_te ct JOIN ca_lam_viec clv ON clv.ma_ca=ct.ma_ca "
                + "JOIN nhan_vien nv ON nv.ma_nhan_vien=ct.ma_nhan_vien "
                + "WHERE ct.ma_nhan_vien=:nv AND ct.ngay_lam BETWEEN :tu AND :den ORDER BY ct.ngay_lam DESC";
        return jdbc.query(sql, new MapSqlParameterSource().addValue("nv", maNhanVien).addValue("tu",tuNgay).addValue("den",denNgay), (rs,i) -> new CaLamThucTeResponse(rs.getLong("ma_ca_lam"),rs.getLong("ma_ca"),rs.getString("ten_ca"),rs.getLong("ma_nhan_vien"),rs.getString("ma_nhan_vien_code"),rs.getString("ho_ten"),rs.getDate("ngay_lam").toLocalDate(),rs.getBigDecimal("tien_dau_ca"),rs.getBigDecimal("tien_thuc_te"),rs.getBigDecimal("tien_ky_vong"),rs.getBigDecimal("chenh_lech"),rs.getTimestamp("bat_dau_luc")==null?null:rs.getTimestamp("bat_dau_luc").toLocalDateTime(),rs.getTimestamp("ket_thuc_luc")==null?null:rs.getTimestamp("ket_thuc_luc").toLocalDateTime(),rs.getString("trang_thai"),rs.getBoolean("cho_phep_cham_bu")));
    }

    public List<CaLamThucTeResponse> danhSachTatCaCa(java.time.LocalDate tuNgay, java.time.LocalDate denNgay) {
        String sql = "SELECT ct.ma_ca_lam, ct.ma_ca, clv.ten_ca, ct.ma_nhan_vien, nv.ma_nhan_vien_code, nv.ho_ten, "
                + "ct.ngay_lam, ct.tien_dau_ca, ct.tien_thuc_te, ct.tien_ky_vong, ct.chenh_lech, ct.bat_dau_luc, "
                + "ct.ket_thuc_luc, ct.trang_thai, ct.cho_phep_cham_bu "
                + "FROM ca_lam_thuc_te ct JOIN ca_lam_viec clv ON clv.ma_ca=ct.ma_ca "
                + "JOIN nhan_vien nv ON nv.ma_nhan_vien=ct.ma_nhan_vien "
                + "WHERE ct.ngay_lam BETWEEN :tu AND :den ORDER BY ct.ngay_lam DESC, clv.gio_bat_dau";
        return jdbc.query(sql,new MapSqlParameterSource().addValue("tu",tuNgay).addValue("den",denNgay),(rs,i)->new CaLamThucTeResponse(rs.getLong("ma_ca_lam"),rs.getLong("ma_ca"),rs.getString("ten_ca"),rs.getLong("ma_nhan_vien"),rs.getString("ma_nhan_vien_code"),rs.getString("ho_ten"),rs.getDate("ngay_lam").toLocalDate(),rs.getBigDecimal("tien_dau_ca"),rs.getBigDecimal("tien_thuc_te"),rs.getBigDecimal("tien_ky_vong"),rs.getBigDecimal("chenh_lech"),rs.getTimestamp("bat_dau_luc")==null?null:rs.getTimestamp("bat_dau_luc").toLocalDateTime(),rs.getTimestamp("ket_thuc_luc")==null?null:rs.getTimestamp("ket_thuc_luc").toLocalDateTime(),rs.getString("trang_thai"),rs.getBoolean("cho_phep_cham_bu")));
    }

    public int batDauCa(Long maCaLam) {
        String sql = """
            UPDATE ca_lam_thuc_te
            SET bat_dau_luc = CURRENT_TIMESTAMP
            WHERE ma_ca_lam = :maCaLam
              AND trang_thai = 'DANG_MO'
              AND (ngay_lam = CURRENT_DATE OR cho_phep_cham_bu = 1)
              AND bat_dau_luc IS NULL
            """;

        return jdbc.update(
                sql,
                new MapSqlParameterSource("maCaLam", maCaLam)
        );
    }

    public Long nhanVienCuaTaiKhoan(String username) {
        return jdbc.queryForObject("SELECT ma_nhan_vien FROM tai_khoan WHERE ten_dang_nhap=:u AND ma_nhan_vien IS NOT NULL", new MapSqlParameterSource("u", username), Long.class);
    }

    public boolean caThuocNhanVien(Long maCaLam, Long maNhanVien) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM ca_lam_thuc_te WHERE ma_ca_lam=:id AND ma_nhan_vien=:nv", new MapSqlParameterSource().addValue("id", maCaLam).addValue("nv", maNhanVien), Integer.class);
        return count != null && count > 0;
    }

    public int suaGioCong(Long maCaLam, Long actor, String truong, java.time.LocalDateTime gioMoi, String lyDo) {
        var before = jdbc.queryForMap("SELECT bat_dau_luc, ket_thuc_luc FROM ca_lam_thuc_te WHERE ma_ca_lam=:id", new MapSqlParameterSource("id", maCaLam));
        Object gioCu = before.get(truong.equals("BAT_DAU") ? "bat_dau_luc" : "ket_thuc_luc");
        jdbc.update("INSERT INTO lich_su_chinh_sua_cong(ma_ca_lam, truong_duoc_sua, gio_cu, gio_moi, ly_do, ma_nguoi_sua) VALUES(:id,:field,:old,:new,:reason,:actor)", new MapSqlParameterSource().addValue("id",maCaLam).addValue("field",truong).addValue("old",gioCu).addValue("new",gioMoi).addValue("reason",lyDo).addValue("actor",actor));
        String column = truong.equals("BAT_DAU") ? "bat_dau_luc" : "ket_thuc_luc";
        return jdbc.update("UPDATE ca_lam_thuc_te SET " + column + "=:gio, ma_xac_nhan=:actor WHERE ma_ca_lam=:id", new MapSqlParameterSource().addValue("gio",gioMoi).addValue("actor",actor).addValue("id",maCaLam));
    }

    public int taoYeuCauChinhCong(Long maCaLam, Long actor, String truong, java.time.LocalDateTime gioMoi, String lyDo) {
        String column = "BAT_DAU".equals(truong) ? "bat_dau_luc" : "ket_thuc_luc";
        Object oldTime = jdbc.queryForObject("SELECT " + column + " FROM ca_lam_thuc_te WHERE ma_ca_lam=:id", new MapSqlParameterSource("id", maCaLam), Object.class);
        String sql = "INSERT INTO lich_su_chinh_sua_cong "
                + "(ma_ca_lam, truong_duoc_sua, gio_cu, gio_moi, ly_do, ma_nguoi_sua, trang_thai_yeu_cau) "
                + "VALUES (:id, :field, :oldTime, :newTime, :reason, :actor, 'CHO_DUYET')";
        return jdbc.update(sql, new MapSqlParameterSource().addValue("id", maCaLam)
                .addValue("field", truong).addValue("oldTime", oldTime).addValue("newTime", gioMoi)
                .addValue("reason", lyDo).addValue("actor", actor));
    }

    public List<Map<String,Object>> yeuCauChoDuyet(Long maCuaHang) {
        return jdbc.queryForList("SELECT ls.ma_lich_su,ls.ma_ca_lam,ls.truong_duoc_sua,ls.gio_cu,ls.gio_moi,ls.ly_do,nv.ho_ten,ls.sua_luc FROM lich_su_chinh_sua_cong ls JOIN ca_lam_thuc_te ct ON ct.ma_ca_lam=ls.ma_ca_lam JOIN ca_lam_viec clv ON clv.ma_ca=ct.ma_ca JOIN nhan_vien nv ON nv.ma_nhan_vien=ct.ma_nhan_vien WHERE clv.ma_cua_hang=:store AND ls.trang_thai_yeu_cau='CHO_DUYET' ORDER BY ls.sua_luc",new MapSqlParameterSource("store",maCuaHang));
    }

    public int xuLyYeuCau(Long id, Long manager, boolean approve, String ghiChu) {
        if (approve) {
            jdbc.update("UPDATE ca_lam_thuc_te ct JOIN lich_su_chinh_sua_cong ls ON ls.ma_ca_lam=ct.ma_ca_lam SET ct.bat_dau_luc=IF(ls.truong_duoc_sua='BAT_DAU',ls.gio_moi,ct.bat_dau_luc),ct.ket_thuc_luc=IF(ls.truong_duoc_sua='KET_THUC',ls.gio_moi,ct.ket_thuc_luc),ct.ma_xac_nhan=:manager WHERE ls.ma_lich_su=:id AND ls.trang_thai_yeu_cau='CHO_DUYET'",new MapSqlParameterSource().addValue("manager",manager).addValue("id",id));
        }
        return jdbc.update("UPDATE lich_su_chinh_sua_cong SET trang_thai_yeu_cau=:status,ma_nguoi_duyet=:manager,xu_ly_luc=CURRENT_TIMESTAMP,ghi_chu_duyet=:note WHERE ma_lich_su=:id AND trang_thai_yeu_cau='CHO_DUYET'",new MapSqlParameterSource().addValue("status",approve?"DA_DUYET":"TU_CHOI").addValue("manager",manager).addValue("note",ghiChu).addValue("id",id));
    }

    public int suaDeXuatCong(Long id, String field, java.time.LocalDateTime gioMoi, String lyDo, Long store) {
        return jdbc.update("UPDATE lich_su_chinh_sua_cong ls JOIN ca_lam_thuc_te ct ON ct.ma_ca_lam=ls.ma_ca_lam JOIN ca_lam_viec clv ON clv.ma_ca=ct.ma_ca SET ls.truong_duoc_sua=:field,ls.gio_moi=:time,ls.ly_do=:reason WHERE ls.ma_lich_su=:id AND ls.trang_thai_yeu_cau='CHO_DUYET' AND clv.ma_cua_hang=:store",new MapSqlParameterSource().addValue("field",field).addValue("time",gioMoi).addValue("reason",lyDo).addValue("id",id).addValue("store",store));
    }

    public int ketThucCa(Long maCaLam) {
        String sql = """
            UPDATE ca_lam_thuc_te
            SET ket_thuc_luc = CURRENT_TIMESTAMP,
                trang_thai = 'DA_DONG',
                cho_phep_cham_bu = 0
            WHERE ma_ca_lam = :maCaLam
              AND trang_thai = 'DANG_MO'
              AND (ngay_lam = CURRENT_DATE OR cho_phep_cham_bu = 1)
              AND bat_dau_luc IS NOT NULL
              AND ket_thuc_luc IS NULL
            """;

        return jdbc.update(
                sql,
                new MapSqlParameterSource("maCaLam", maCaLam)
        );
    }

    public int capQuyenChamBu(Long maCaLam, Long admin, boolean allow, String reason) {
        int changed = jdbc.update("UPDATE ca_lam_thuc_te SET cho_phep_cham_bu=:allow WHERE ma_ca_lam=:id", new MapSqlParameterSource().addValue("allow", allow).addValue("id", maCaLam));
        if (changed > 0) jdbc.update("INSERT INTO lich_su_mo_cham_bu(ma_ca_lam,cho_phep,ly_do,ma_admin) VALUES(:id,:allow,:reason,:admin)", new MapSqlParameterSource().addValue("id", maCaLam).addValue("allow", allow).addValue("reason", reason).addValue("admin", admin));
        return changed;
    }

}
