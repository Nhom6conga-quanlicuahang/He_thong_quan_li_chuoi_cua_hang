
package com.nhom6conga.foodchain.modules.director.repository;

import com.nhom6conga.foodchain.modules.director.dto.ApprovalDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public class DirectorApprovalRepository {

    private final JdbcTemplate jdbcTemplate;

    public DirectorApprovalRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ApprovalDTO> findAll() {
        String sql = """
            SELECT * FROM (
                SELECT
                    d.ma_de_xuat AS id,
                    'DE_XUAT' AS loaiDeXuat,
                    CONCAT('DX-', d.ma_de_xuat) AS maHienThi,
                    d.loai_de_xuat AS tieuDe,
                    d.noi_dung AS noiDung,
                    d.tao_luc AS taoLuc,
                    d.trang_thai AS trangThai,
                    NULL AS cuaHang,
                    tk.ten_dang_nhap AS nguoiDeXuat,
                    NULL AS soTien
                FROM de_xuat_phe_duyet d
                LEFT JOIN tai_khoan tk
                    ON tk.ma_tai_khoan = d.ma_nguoi_de_xuat

                UNION ALL

                SELECT
                    d.ma_de_nghi AS id,
                    'NHAP_HANG' AS loaiDeXuat,
                    d.so_de_nghi AS maHienThi,
                    'Đề nghị nhập hàng' AS tieuDe,
                    d.ly_do AS noiDung,
                    d.ngay_de_nghi AS taoLuc,
                    d.trang_thai AS trangThai,
                    ch.ten_cua_hang AS cuaHang,
                    tk.ten_dang_nhap AS nguoiDeXuat,
                    NULL AS soTien
                FROM de_nghi_nhap_hang d
                LEFT JOIN kho k ON k.ma_kho = d.ma_kho
                LEFT JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
                LEFT JOIN tai_khoan tk
                    ON tk.ma_tai_khoan = d.ma_nguoi_de_nghi

                UNION ALL

                SELECT
                    d.ma_de_nghi_chi AS id,
                    'CHI_PHI' AS loaiDeXuat,
                    d.so_de_nghi AS maHienThi,
                    'Đề nghị chi phí' AS tieuDe,
                    d.noi_dung AS noiDung,
                    d.tao_luc AS taoLuc,
                    d.trang_thai AS trangThai,
                    ch.ten_cua_hang AS cuaHang,
                    tk.ten_dang_nhap AS nguoiDeXuat,
                    d.so_tien_de_xuat AS soTien
                FROM de_nghi_chi_phi d
                LEFT JOIN cua_hang ch
                    ON ch.ma_cua_hang = d.ma_cua_hang
                LEFT JOIN tai_khoan tk
                    ON tk.ma_tai_khoan = d.ma_nguoi_de_nghi

                UNION ALL

                SELECT
                    d.ma_khuyen_mai AS id,
                    'KHUYEN_MAI' AS loaiDeXuat,
                    d.ma_khuyen_mai_code AS maHienThi,
                    d.ten_khuyen_mai AS tieuDe,
                    d.mo_ta AS noiDung,
                    d.bat_dau AS taoLuc,
                    d.trang_thai AS trangThai,
                    NULL AS cuaHang,
                    tk.ten_dang_nhap AS nguoiDeXuat,
                    d.ngan_sach AS soTien
                FROM chuong_trinh_khuyen_mai d
                LEFT JOIN tai_khoan tk
                    ON tk.ma_tai_khoan = d.nguoi_tao

                UNION ALL

                SELECT
                    d.ma_cau_hinh AS id,
                    'TICH_DIEM' AS loaiDeXuat,
                    CONCAT('TD-', d.ma_cau_hinh) AS maHienThi,
                    'Cấu hình tích điểm' AS tieuDe,
                    CONCAT('Tỷ lệ tích điểm: ', d.ty_le_tich_diem) AS noiDung,
                    d.hieu_luc_tu AS taoLuc,
                    d.trang_thai AS trangThai,
                    NULL AS cuaHang,
                    tk.ten_dang_nhap AS nguoiDeXuat,
                    NULL AS soTien
                FROM cau_hinh_tich_diem d
                LEFT JOIN tai_khoan tk
                    ON tk.ma_tai_khoan = d.nguoi_tao

                UNION ALL

                SELECT
                    d.ma_ke_hoach AS id,
                    'KE_HOACH' AS loaiDeXuat,
                    CONCAT('KH-', d.ma_ke_hoach) AS maHienThi,
                    CONCAT('Kế hoạch doanh thu ', d.cap_ke_hoach) AS tieuDe,
                    CONCAT(
                        d.chu_ky, ' năm ', d.nam,
                        IF(d.quy IS NULL, '', CONCAT(' - Quý ', d.quy))
                    ) AS noiDung,
                    d.tao_luc AS taoLuc,
                    d.trang_thai AS trangThai,
                    ch.ten_cua_hang AS cuaHang,
                    tk.ten_dang_nhap AS nguoiDeXuat,
                    d.so_tien_muc_tieu AS soTien
                FROM ke_hoach_doanh_thu d
                LEFT JOIN cua_hang ch
                    ON ch.ma_cua_hang = d.ma_cua_hang
                LEFT JOIN tai_khoan tk
                    ON tk.ma_tai_khoan = d.ma_nguoi_lap

                UNION ALL

                SELECT
                    d.ma_dieu_chuyen AS id,
                    'DIEU_CHUYEN' AS loaiDeXuat,
                    d.so_phieu AS maHienThi,
                    'Phiếu điều chuyển hàng' AS tieuDe,
                    d.ghi_chu AS noiDung,
                    d.tao_luc AS taoLuc,
                    d.trang_thai AS trangThai,
                    CONCAT(
                        COALESCE(ch1.ten_cua_hang, 'Kho xuất'),
                        ' → ',
                        COALESCE(ch2.ten_cua_hang, 'Kho nhận')
                    ) AS cuaHang,
                    tk.ten_dang_nhap AS nguoiDeXuat,
                    NULL AS soTien
                FROM phieu_dieu_chuyen d
                LEFT JOIN kho k1 ON k1.ma_kho = d.ma_kho_xuat
                LEFT JOIN cua_hang ch1 ON ch1.ma_cua_hang = k1.ma_cua_hang
                LEFT JOIN kho k2 ON k2.ma_kho = d.ma_kho_nhan
                LEFT JOIN cua_hang ch2 ON ch2.ma_cua_hang = k2.ma_cua_hang
                LEFT JOIN tai_khoan tk
                    ON tk.ma_tai_khoan = d.ma_yeu_cau_boi

                UNION ALL

                SELECT
                    d.ma_hang_hong AS id,
                    'HANG_HONG' AS loaiDeXuat,
                    d.so_phieu AS maHienThi,
                    'Phiếu hàng hỏng' AS tieuDe,
                    d.ly_do AS noiDung,
                    d.ngay_lap AS taoLuc,
                    d.trang_thai AS trangThai,
                    ch.ten_cua_hang AS cuaHang,
                    tk.ten_dang_nhap AS nguoiDeXuat,
                    NULL AS soTien
                FROM phieu_hang_hong d
                LEFT JOIN kho k ON k.ma_kho = d.ma_kho
                LEFT JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
                LEFT JOIN tai_khoan tk
                    ON tk.ma_tai_khoan = d.ma_tao_boi

                UNION ALL

                SELECT
                    d.ma_kiem_ke AS id,
                    'KIEM_KE' AS loaiDeXuat,
                    d.so_phieu AS maHienThi,
                    'Phiếu kiểm kê' AS tieuDe,
                    d.ghi_chu AS noiDung,
                    d.ngay_kiem_ke AS taoLuc,
                    d.trang_thai AS trangThai,
                    ch.ten_cua_hang AS cuaHang,
                    tk.ten_dang_nhap AS nguoiDeXuat,
                    NULL AS soTien
                FROM phieu_kiem_ke d
                LEFT JOIN kho k ON k.ma_kho = d.ma_kho
                LEFT JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
                LEFT JOIN tai_khoan tk
                    ON tk.ma_tai_khoan = d.ma_tao_boi
            ) AS approvals
            ORDER BY taoLuc DESC
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Timestamp timestamp = rs.getTimestamp("taoLuc");

            return new ApprovalDTO(
                    rs.getLong("id"),
                    rs.getString("loaiDeXuat"),
                    rs.getString("maHienThi"),
                    rs.getString("tieuDe"),
                    rs.getString("noiDung"),
                    timestamp == null ? null : timestamp.toLocalDateTime(),
                    rs.getString("trangThai"),
                    rs.getString("cuaHang"),
                    rs.getString("nguoiDeXuat"),
                    rs.getBigDecimal("soTien")
            );
        });
    }

    public int updateDecision(
            String type,
            Long id,
            Long maTaiKhoan,
            boolean approved
    ) {
        String status = approved ? "DA_DUYET" : "TU_CHOI";

        String sql = switch (type) {
            case "DE_XUAT" -> """
                UPDATE de_xuat_phe_duyet
                SET trang_thai = ?,
                    ma_nguoi_phe_duyet = ?,
                    xu_ly_luc = NOW()
                WHERE ma_de_xuat = ? AND trang_thai = 'CHO_DUYET'
                """;

            case "NHAP_HANG" -> """
                UPDATE de_nghi_nhap_hang
                SET trang_thai = ?,
                    ma_nguoi_duyet = ?
                WHERE ma_de_nghi = ? AND trang_thai = 'CHO_DUYET'
                """;

            case "CHI_PHI" -> """
                UPDATE de_nghi_chi_phi
                SET trang_thai = ?,
                    ma_nguoi_duyet = ?
                WHERE ma_de_nghi_chi = ? AND trang_thai = 'CHO_DUYET'
                """;

            case "KHUYEN_MAI" -> """
                UPDATE chuong_trinh_khuyen_mai
                SET trang_thai = ?,
                    nguoi_duyet = ?
                WHERE ma_khuyen_mai = ? AND trang_thai = 'CHO_DUYET'
                """;

            case "TICH_DIEM" -> """
                UPDATE cau_hinh_tich_diem
                SET trang_thai = ?,
                    nguoi_duyet = ?
                WHERE ma_cau_hinh = ? AND trang_thai = 'CHO_DUYET'
                """;

            case "KE_HOACH" -> """
                UPDATE ke_hoach_doanh_thu
                SET trang_thai = ?,
                    ma_nguoi_duyet = ?
                WHERE ma_ke_hoach = ? AND trang_thai = 'CHO_DUYET'
                """;

            case "DIEU_CHUYEN" -> """
                UPDATE phieu_dieu_chuyen
                SET trang_thai = ?,
                    ma_duyet_boi = ?
                WHERE ma_dieu_chuyen = ? AND trang_thai = 'CHO_DUYET'
                """;

            case "HANG_HONG" -> """
                UPDATE phieu_hang_hong
                SET trang_thai = ?,
                    ma_duyet_boi = ?
                WHERE ma_hang_hong = ? AND trang_thai = 'CHO_DUYET'
                """;

            case "KIEM_KE" -> """
                UPDATE phieu_kiem_ke
                SET trang_thai = ?,
                    ma_duyet_boi = ?
                WHERE ma_kiem_ke = ? AND trang_thai = 'CHO_DUYET'
                """;

            default -> throw new IllegalArgumentException(
                    "Loại đề xuất không được hỗ trợ: " + type
            );
        };

        // Cấu hình tích điểm chuyển sang trạng thái áp dụng khi được duyệt.
        if ("TICH_DIEM".equals(type) && approved) {
            status = "DANG_AP_DUNG";
        }

        return jdbcTemplate.update(sql, status, maTaiKhoan, id);
    }
}
