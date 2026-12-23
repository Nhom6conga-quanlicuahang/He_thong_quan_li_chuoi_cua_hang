
package com.nhom6conga.foodchain.modules.director.repository;

import com.nhom6conga.foodchain.modules.director.dto.ApprovalDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.HashMap;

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

    public void saveRejectionReason(
            String type,
            Long id,
            Long maTaiKhoan,
            String rejectionReason
    ) {
        jdbcTemplate.update("""
                INSERT INTO lich_su_tu_choi_de_xuat
                    (loai_de_xuat, ma_ban_ghi, ma_nguoi_tu_choi, ly_do)
                VALUES (?, ?, ?, ?)
                """, type, id, maTaiKhoan, rejectionReason);
    }

    public String findLatestRejectionReason(String type, Long id) {
        List<String> reasons = jdbcTemplate.query("""
                SELECT ly_do
                FROM lich_su_tu_choi_de_xuat
                WHERE loai_de_xuat = ? AND ma_ban_ghi = ?
                ORDER BY tu_choi_luc DESC, ma_lich_su DESC
                LIMIT 1
                """, (rs, rowNum) -> rs.getString("ly_do"), type, id);
        return reasons.isEmpty() ? null : reasons.get(0);
    }

    public Map<String, Object> findDetail(String type, Long id) {

        String headerSql;
        String itemsSql = null;

        switch (type) {

            case "DE_XUAT" -> {
                headerSql = """
                    SELECT
                        d.loai_de_xuat AS 'Loại đề xuất',
                        d.bang_tham_chieu AS 'Bảng tham chiếu',
                        d.ma_ban_ghi AS 'Mã bản ghi liên quan',
                        d.noi_dung AS 'Nội dung',
                        d.trang_thai AS 'Trạng thái',
                        d.tao_luc AS 'Thời gian tạo',
                        tk.ten_dang_nhap AS 'Người đề xuất'
                    FROM de_xuat_phe_duyet d
                    LEFT JOIN tai_khoan tk
                        ON tk.ma_tai_khoan = d.ma_nguoi_de_xuat
                    WHERE d.ma_de_xuat = ?
                    """;
            }

            case "NHAP_HANG" -> {
                headerSql = """
                    SELECT
                        d.so_de_nghi AS 'Số đề nghị',
                        k.ten_kho AS 'Kho nhập',
                        ch.ten_cua_hang AS 'Cửa hàng',
                        d.ly_do AS 'Lý do đề nghị',
                        d.ngay_de_nghi AS 'Ngày đề nghị',
                        d.trang_thai AS 'Trạng thái',
                        tk.ten_dang_nhap AS 'Người đề nghị'
                    FROM de_nghi_nhap_hang d
                    LEFT JOIN kho k ON k.ma_kho = d.ma_kho
                    LEFT JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
                    LEFT JOIN tai_khoan tk
                        ON tk.ma_tai_khoan = d.ma_nguoi_de_nghi
                    WHERE d.ma_de_nghi = ?
                    """;

                itemsSql = """
                    SELECT
                        sp.ma_san_pham_code AS 'Mã sản phẩm',
                        sp.ten_san_pham AS 'Tên sản phẩm',
                        dv.ten_don_vi AS 'Đơn vị',
                        ct.so_luong_de_nghi AS 'Số lượng đề nghị',
                        ct.ghi_chu AS 'Ghi chú'
                    FROM ct_de_nghi_nhap ct
                    JOIN san_pham sp ON sp.ma_san_pham = ct.ma_san_pham
                    JOIN don_vi_tinh dv ON dv.ma_don_vi = sp.ma_don_vi
                    WHERE ct.ma_de_nghi = ?
                    """;
            }

            case "CHI_PHI" -> {
                headerSql = """
                    SELECT
                        d.so_de_nghi AS 'Số đề nghị',
                        ch.ten_cua_hang AS 'Cửa hàng',
                        d.noi_dung AS 'Nội dung chi phí',
                        d.so_tien_de_xuat AS 'Số tiền đề xuất',
                        d.chung_tu_minh_chung AS 'Chứng từ minh chứng',
                        d.trang_thai AS 'Trạng thái',
                        d.tao_luc AS 'Thời gian tạo',
                        tk.ten_dang_nhap AS 'Người đề nghị'
                    FROM de_nghi_chi_phi d
                    LEFT JOIN cua_hang ch ON ch.ma_cua_hang = d.ma_cua_hang
                    LEFT JOIN tai_khoan tk
                        ON tk.ma_tai_khoan = d.ma_nguoi_de_nghi
                    WHERE d.ma_de_nghi_chi = ?
                    """;
            }

            case "KHUYEN_MAI" -> {
                headerSql = """
                    SELECT
                        d.ma_khuyen_mai_code AS 'Mã khuyến mãi',
                        d.ten_khuyen_mai AS 'Tên chương trình',
                        d.mo_ta AS 'Mô tả',
                        d.loai_giam AS 'Loại giảm',
                        d.gia_tri_giam AS 'Giá trị giảm',
                        d.giam_toi_da AS 'Giảm tối đa',
                        d.don_toi_thieu AS 'Đơn tối thiểu',
                        d.ngan_sach AS 'Ngân sách',
                        d.bat_dau AS 'Bắt đầu',
                        d.ket_thuc AS 'Kết thúc',
                        d.trang_thai AS 'Trạng thái',
                        tk.ten_dang_nhap AS 'Người tạo'
                    FROM chuong_trinh_khuyen_mai d
                    LEFT JOIN tai_khoan tk
                        ON tk.ma_tai_khoan = d.nguoi_tao
                    WHERE d.ma_khuyen_mai = ?
                    """;

                itemsSql = """
                    SELECT
                        sp.ma_san_pham_code AS 'Mã sản phẩm',
                        sp.ten_san_pham AS 'Tên sản phẩm',
                        sp.gia_ban AS 'Giá bán'
                    FROM km_san_pham km
                    JOIN san_pham sp ON sp.ma_san_pham = km.ma_san_pham
                    WHERE km.ma_khuyen_mai = ?
                    """;
            }

            case "TICH_DIEM" -> {
                headerSql = """
                    SELECT
                        d.ty_le_tich_diem AS 'Tỷ lệ tích điểm',
                        d.gia_tri_mot_diem AS 'Giá trị một điểm',
                        d.ngay_het_han_thang AS 'Thời hạn điểm (tháng)',
                        d.diem_toi_thieu_doi AS 'Điểm tối thiểu đổi',
                        d.hieu_luc_tu AS 'Hiệu lực từ',
                        d.hieu_luc_den AS 'Hiệu lực đến',
                        d.trang_thai AS 'Trạng thái',
                        tk.ten_dang_nhap AS 'Người tạo'
                    FROM cau_hinh_tich_diem d
                    LEFT JOIN tai_khoan tk
                        ON tk.ma_tai_khoan = d.nguoi_tao
                    WHERE d.ma_cau_hinh = ?
                    """;
            }

            case "KE_HOACH" -> {
                headerSql = """
                    SELECT
                        d.cap_ke_hoach AS 'Cấp kế hoạch',
                        d.chu_ky AS 'Chu kỳ',
                        d.nam AS 'Năm',
                        d.quy AS 'Quý',
                        d.so_tien_muc_tieu AS 'Mục tiêu doanh thu',
                        ch.ten_cua_hang AS 'Cửa hàng',
                        kv.ten_khu_vuc AS 'Khu vực',
                        d.trang_thai AS 'Trạng thái',
                        d.tao_luc AS 'Thời gian tạo',
                        tk.ten_dang_nhap AS 'Người lập'
                    FROM ke_hoach_doanh_thu d
                    LEFT JOIN cua_hang ch
                        ON ch.ma_cua_hang = d.ma_cua_hang
                    LEFT JOIN khu_vuc kv
                        ON kv.ma_khu_vuc = COALESCE(d.ma_khu_vuc, ch.ma_khu_vuc)
                    LEFT JOIN tai_khoan tk
                        ON tk.ma_tai_khoan = d.ma_nguoi_lap
                    WHERE d.ma_ke_hoach = ?
                    """;
            }

            case "DIEU_CHUYEN" -> {
                headerSql = """
                    SELECT
                        d.so_phieu AS 'Số phiếu',
                        k1.ten_kho AS 'Kho xuất',
                        ch1.ten_cua_hang AS 'Cửa hàng xuất',
                        k2.ten_kho AS 'Kho nhận',
                        ch2.ten_cua_hang AS 'Cửa hàng nhận',
                        d.ghi_chu AS 'Ghi chú',
                        d.tao_luc AS 'Thời gian tạo',
                        d.trang_thai AS 'Trạng thái',
                        tk.ten_dang_nhap AS 'Người yêu cầu'
                    FROM phieu_dieu_chuyen d
                    LEFT JOIN kho k1 ON k1.ma_kho = d.ma_kho_xuat
                    LEFT JOIN cua_hang ch1 ON ch1.ma_cua_hang = k1.ma_cua_hang
                    LEFT JOIN kho k2 ON k2.ma_kho = d.ma_kho_nhan
                    LEFT JOIN cua_hang ch2 ON ch2.ma_cua_hang = k2.ma_cua_hang
                    LEFT JOIN tai_khoan tk
                        ON tk.ma_tai_khoan = d.ma_yeu_cau_boi
                    WHERE d.ma_dieu_chuyen = ?
                    """;

                itemsSql = """
                    SELECT
                        sp.ma_san_pham_code AS 'Mã sản phẩm',
                        sp.ten_san_pham AS 'Tên sản phẩm',
                        lh.ma_lo_code AS 'Mã lô',
                        ct.so_luong_xuat AS 'Số lượng xuất',
                        ct.so_luong_nhan AS 'Số lượng nhận',
                        ct.ly_do_chenh_lech AS 'Lý do chênh lệch'
                    FROM ct_dieu_chuyen ct
                    JOIN san_pham sp ON sp.ma_san_pham = ct.ma_san_pham
                    LEFT JOIN lo_hang lh ON lh.ma_lo_hang = ct.ma_lo_hang
                    WHERE ct.ma_dieu_chuyen = ?
                    """;
            }

            case "HANG_HONG" -> {
                headerSql = """
                    SELECT
                        d.so_phieu AS 'Số phiếu',
                        k.ten_kho AS 'Kho',
                        ch.ten_cua_hang AS 'Cửa hàng',
                        d.ly_do AS 'Lý do hàng hỏng',
                        d.ngay_lap AS 'Ngày lập',
                        d.trang_thai AS 'Trạng thái',
                        tk.ten_dang_nhap AS 'Người lập'
                    FROM phieu_hang_hong d
                    LEFT JOIN kho k ON k.ma_kho = d.ma_kho
                    LEFT JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
                    LEFT JOIN tai_khoan tk
                        ON tk.ma_tai_khoan = d.ma_tao_boi
                    WHERE d.ma_hang_hong = ?
                    """;

                itemsSql = """
                    SELECT
                        sp.ma_san_pham_code AS 'Mã sản phẩm',
                        sp.ten_san_pham AS 'Tên sản phẩm',
                        lh.ma_lo_code AS 'Mã lô',
                        ct.so_luong AS 'Số lượng hỏng'
                    FROM ct_hang_hong ct
                    JOIN san_pham sp ON sp.ma_san_pham = ct.ma_san_pham
                    LEFT JOIN lo_hang lh ON lh.ma_lo_hang = ct.ma_lo_hang
                    WHERE ct.ma_hang_hong = ?
                    """;
            }

            case "KIEM_KE" -> {
                headerSql = """
                    SELECT
                        d.so_phieu AS 'Số phiếu',
                        k.ten_kho AS 'Kho kiểm kê',
                        ch.ten_cua_hang AS 'Cửa hàng',
                        d.ngay_kiem_ke AS 'Ngày kiểm kê',
                        d.ghi_chu AS 'Ghi chú',
                        d.trang_thai AS 'Trạng thái'
                    FROM phieu_kiem_ke d
                    LEFT JOIN kho k ON k.ma_kho = d.ma_kho
                    LEFT JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
                    WHERE d.ma_kiem_ke = ?
                    """;

                itemsSql = """
                    SELECT
                        sp.ma_san_pham_code AS 'Mã sản phẩm',
                        sp.ten_san_pham AS 'Tên sản phẩm',
                        lh.ma_lo_code AS 'Mã lô',
                        ct.so_luong_he_thong AS 'Số lượng hệ thống',
                        ct.so_luong_thuc_te AS 'Số lượng thực tế',
                        (ct.so_luong_thuc_te - ct.so_luong_he_thong)
                            AS 'Chênh lệch',
                        ct.ly_do_chenh_lech AS 'Lý do chênh lệch'
                    FROM ct_kiem_ke ct
                    JOIN san_pham sp ON sp.ma_san_pham = ct.ma_san_pham
                    LEFT JOIN lo_hang lh ON lh.ma_lo_hang = ct.ma_lo_hang
                    WHERE ct.ma_kiem_ke = ?
                    """;
            }

            default -> throw new IllegalArgumentException(
                    "Loại đề xuất không hợp lệ: " + type
            );
        }

        Map<String, Object> result = new LinkedHashMap<>();

        Map<String, Object> header = jdbcTemplate.queryForMap(
                headerSql, id
        );

        List<Map<String, Object>> items = itemsSql == null
                ? new ArrayList<>()
                : jdbcTemplate.queryForList(itemsSql, id);

        result.put("header", header);
        result.put("items", items);

        return result;
    }
}
