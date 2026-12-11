package com.nhom6conga.foodchain.modules.chain.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;
import java.util.Map;

@Repository
public class ChainRepository {

    private final JdbcTemplate jdbcTemplate;

    public ChainRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<String, Object> getDashboardSummary(Date from, Date to) {
        String sql = """
            SELECT
                (SELECT COUNT(*) FROM cua_hang WHERE trang_thai = 'HOAT_DONG') AS so_cua_hang,
                (SELECT COUNT(*) FROM khu_vuc WHERE trang_thai = 'HOAT_DONG') AS so_khu_vuc,
                (SELECT COUNT(*) FROM hoa_don
                    WHERE trang_thai IN ('DA_THANH_TOAN','HOAN_MOT_PHAN','DA_HOAN')
                      AND ngay_lap >= ? AND ngay_lap < ?) AS so_hoa_don,
                (SELECT COALESCE(SUM(hd.tong_thanh_toan - COALESCE(ht.tong_hoan, 0)), 0)
                 FROM hoa_don hd
                 LEFT JOIN (
                    SELECT pt.ma_hoa_don, SUM(pht.so_tien) AS tong_hoan
                    FROM phieu_tra_hang pt
                    JOIN phieu_hoan_tien pht ON pht.ma_tra_hang = pt.ma_tra_hang
                    WHERE pht.trang_thai = 'DA_HOAN'
                    GROUP BY pt.ma_hoa_don
                 ) ht ON ht.ma_hoa_don = hd.ma_hoa_don
                 WHERE hd.trang_thai IN ('DA_THANH_TOAN','HOAN_MOT_PHAN','DA_HOAN')
                   AND hd.ngay_lap >= ? AND hd.ngay_lap < ?) AS doanh_thu,
                (SELECT COALESCE(SUM(tk.so_luong), 0) FROM ton_kho tk
                    JOIN kho k ON k.ma_kho = tk.ma_kho
                    JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
                    WHERE k.trang_thai = 'HOAT_DONG' AND ch.trang_thai = 'HOAT_DONG') AS tong_ton_kho,
                (SELECT COUNT(DISTINCT lh.ma_lo_hang) FROM lo_hang lh
                    JOIN ton_kho tk ON tk.ma_lo_hang = lh.ma_lo_hang
                    JOIN kho k ON k.ma_kho = lh.ma_kho
                    WHERE lh.trang_thai = 'DANG_SU_DUNG'
                      AND lh.han_su_dung BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 15 DAY)
                      AND tk.so_luong > 0) AS lo_sap_het_han
            """;
        return jdbcTemplate.queryForMap(sql, from, to, from, to);
    }

    public List<Map<String, Object>> getRevenue(Date from, Date to) {
        return jdbcTemplate.queryForList("""
            SELECT ch.ma_cua_hang AS maCuaHang, ch.ten_cua_hang AS cuaHang,
                   kv.ten_khu_vuc AS khuVuc, COUNT(hd.ma_hoa_don) AS soHoaDon,
                   COALESCE(SUM(hd.tong_thanh_toan - COALESCE(ht.tong_hoan, 0)), 0) AS doanhThu
            FROM cua_hang ch
            JOIN khu_vuc kv ON kv.ma_khu_vuc = ch.ma_khu_vuc
            LEFT JOIN hoa_don hd ON hd.ma_cua_hang = ch.ma_cua_hang
                AND hd.trang_thai IN ('DA_THANH_TOAN','HOAN_MOT_PHAN','DA_HOAN')
                AND hd.ngay_lap >= ? AND hd.ngay_lap < ?
            LEFT JOIN (
                SELECT pt.ma_hoa_don, SUM(pht.so_tien) AS tong_hoan
                FROM phieu_tra_hang pt
                JOIN phieu_hoan_tien pht ON pht.ma_tra_hang = pt.ma_tra_hang
                WHERE pht.trang_thai = 'DA_HOAN'
                GROUP BY pt.ma_hoa_don
            ) ht ON ht.ma_hoa_don = hd.ma_hoa_don
            GROUP BY ch.ma_cua_hang, ch.ten_cua_hang, kv.ten_khu_vuc
            ORDER BY doanhThu DESC
            """, from, to);
    }

    public List<Map<String, Object>> getProfit(Date from, Date to) {
        return jdbcTemplate.queryForList("""
            WITH gia_nhap AS (
                SELECT ctn.ma_san_pham,
                       SUM(ctn.thanh_tien) / NULLIF(SUM(ctn.so_luong), 0) AS gia_nhap_binh_quan
                FROM phieu_nhap pn
                JOIN ct_phieu_nhap ctn ON ctn.ma_phieu_nhap = pn.ma_phieu_nhap
                WHERE pn.trang_thai = 'DA_XAC_NHAN' AND pn.loai_nhap = 'MUA_NCC'
                  AND pn.ngay_nhap < ?
                GROUP BY ctn.ma_san_pham
            ), doanh_thu AS (
                SELECT ma_cua_hang, SUM(tong_thanh_toan) AS doanh_thu
                FROM hoa_don
                WHERE trang_thai = 'DA_THANH_TOAN' AND ngay_lap >= ? AND ngay_lap < ?
                GROUP BY ma_cua_hang
            ), gia_von AS (
                SELECT hd.ma_cua_hang,
                       SUM(CASE WHEN gn.gia_nhap_binh_quan IS NOT NULL
                           THEN cthd.so_luong * gn.gia_nhap_binh_quan ELSE 0 END) AS gia_von,
                       SUM(CASE WHEN gn.gia_nhap_binh_quan IS NULL THEN 1 ELSE 0 END) AS dong_thieu_gia_von
                FROM hoa_don hd
                JOIN ct_hoa_don cthd ON cthd.ma_hoa_don = hd.ma_hoa_don
                LEFT JOIN gia_nhap gn ON gn.ma_san_pham = cthd.ma_san_pham
                WHERE hd.trang_thai = 'DA_THANH_TOAN' AND hd.ngay_lap >= ? AND hd.ngay_lap < ?
                GROUP BY hd.ma_cua_hang
            ), chi_phi AS (
                SELECT ma_cua_hang, SUM(so_tien) AS chi_phi_hoat_dong
                FROM phieu_chi
                WHERE trang_thai = 'DA_CHI' AND loai_chi = 'CHI_PHI_HOAT_DONG'
                  AND ngay_chi >= ? AND ngay_chi < ?
                GROUP BY ma_cua_hang
            )
            SELECT ch.ten_cua_hang AS cuaHang,
                   COALESCE(dt.doanh_thu, 0) AS doanhThu,
                   COALESCE(gv.gia_von, 0) AS giaVon,
                   COALESCE(cp.chi_phi_hoat_dong, 0) AS chiPhiHoatDong,
                   CASE WHEN COALESCE(gv.dong_thieu_gia_von, 0) = 0
                        THEN COALESCE(dt.doanh_thu, 0) - COALESCE(gv.gia_von, 0)
                        ELSE NULL END AS loiNhuanGopTamTinh,
                   CASE WHEN COALESCE(gv.dong_thieu_gia_von, 0) = 0
                        THEN COALESCE(dt.doanh_thu, 0) - COALESCE(gv.gia_von, 0)
                             - COALESCE(cp.chi_phi_hoat_dong, 0)
                        ELSE NULL END AS loiNhuanTamTinh,
                   COALESCE(gv.dong_thieu_gia_von, 0) AS soDongThieuGiaVon
            FROM cua_hang ch
            LEFT JOIN doanh_thu dt ON dt.ma_cua_hang = ch.ma_cua_hang
            LEFT JOIN gia_von gv ON gv.ma_cua_hang = ch.ma_cua_hang
            LEFT JOIN chi_phi cp ON cp.ma_cua_hang = ch.ma_cua_hang
            ORDER BY ch.ten_cua_hang
            """, to, from, to, from, to, from, to);
    }

    public List<Map<String, Object>> getOrders(Date from, Date to, String keyword) {
        String search = keyword == null ? "" : keyword.trim();
        return jdbcTemplate.queryForList("""
            SELECT hd.ma_hoa_don_code AS maHoaDon, ch.ten_cua_hang AS cuaHang,
                   nv.ho_ten AS nhanVien, hd.ngay_lap AS ngayLap,
                   hd.tong_tien_hang AS tienHang, hd.tien_giam AS tienGiam,
                   hd.tong_thanh_toan AS thanhToan, hd.trang_thai AS trangThai
            FROM hoa_don hd
            JOIN cua_hang ch ON ch.ma_cua_hang = hd.ma_cua_hang
            JOIN nhan_vien nv ON nv.ma_nhan_vien = hd.ma_nhan_vien
            WHERE hd.ngay_lap >= ? AND hd.ngay_lap < ?
              AND (? = '' OR hd.ma_hoa_don_code LIKE CONCAT('%', ?, '%')
                   OR ch.ten_cua_hang LIKE CONCAT('%', ?, '%'))
            ORDER BY hd.ngay_lap DESC
            LIMIT 300
            """, from, to, search, search, search);
    }

    public List<Map<String, Object>> getInventory(String keyword) {
        String search = keyword == null ? "" : keyword.trim();
        return jdbcTemplate.queryForList("""
            SELECT ch.ten_cua_hang AS cuaHang, k.ten_kho AS kho,
                   sp.ma_san_pham_code AS maSanPham, sp.ten_san_pham AS sanPham,
                   COALESCE(SUM(tk.so_luong), 0) AS soLuongTon,
                   sp.muc_ton_toi_thieu AS mucTonToiThieu,
                   CASE WHEN COALESCE(SUM(tk.so_luong), 0) <= sp.muc_ton_toi_thieu
                        THEN 'TON_THAP' ELSE 'BINH_THUONG' END AS canhBao
            FROM ton_kho tk
            JOIN kho k ON k.ma_kho = tk.ma_kho
            JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
            JOIN san_pham sp ON sp.ma_san_pham = tk.ma_san_pham
            WHERE (? = '' OR sp.ten_san_pham LIKE CONCAT('%', ?, '%')
                   OR sp.ma_san_pham_code LIKE CONCAT('%', ?, '%'))
            GROUP BY ch.ma_cua_hang, ch.ten_cua_hang, k.ma_kho, k.ten_kho,
                     sp.ma_san_pham, sp.ma_san_pham_code, sp.ten_san_pham, sp.muc_ton_toi_thieu
            ORDER BY ch.ten_cua_hang, sp.ten_san_pham
            LIMIT 500
            """, search, search, search);
    }

    public List<Map<String, Object>> getTransfers() {
        return jdbcTemplate.queryForList("""
            SELECT dc.so_phieu AS soPhieu, kx.ten_kho AS khoXuat, kn.ten_kho AS khoNhan,
                   dc.tao_luc AS ngayTao, dc.xuat_luc AS ngayXuat,
                   dc.nhan_luc AS ngayNhan, dc.trang_thai AS trangThai, dc.ghi_chu AS ghiChu
            FROM phieu_dieu_chuyen dc
            JOIN kho kx ON kx.ma_kho = dc.ma_kho_xuat
            JOIN kho kn ON kn.ma_kho = dc.ma_kho_nhan
            ORDER BY dc.tao_luc DESC LIMIT 300
            """);
    }

    public List<Map<String, Object>> getPrices(String keyword) {
        String search = keyword == null ? "" : keyword.trim();
        return jdbcTemplate.queryForList("""
            SELECT sp.ma_san_pham_code AS maSanPham, sp.ten_san_pham AS sanPham,
                   sp.gia_ban AS giaBanHienTai, ls.gia_cu AS giaCu, ls.gia_moi AS giaMoi,
                   ls.hieu_luc_tu AS hieuLucTu, ls.trang_thai AS trangThaiDuyet,
                   ls.ly_do AS lyDo
            FROM san_pham sp
            LEFT JOIN lich_su_gia_ban ls ON ls.ma_san_pham = sp.ma_san_pham
            WHERE (? = '' OR sp.ten_san_pham LIKE CONCAT('%', ?, '%')
                   OR sp.ma_san_pham_code LIKE CONCAT('%', ?, '%'))
            ORDER BY ls.tao_luc DESC, sp.ten_san_pham LIMIT 500
            """, search, search, search);
    }

    public List<Map<String, Object>> getPromotions() {
        return jdbcTemplate.queryForList("""
            SELECT km.ma_khuyen_mai_code AS maKhuyenMai, km.ten_khuyen_mai AS tenKhuyenMai,
                   km.loai_giam AS loaiGiam, km.gia_tri_giam AS giaTriGiam,
                   km.don_toi_thieu AS donToiThieu, km.bat_dau AS batDau,
                   km.ket_thuc AS ketThuc, km.trang_thai AS trangThai,
                   COUNT(ksp.ma_san_pham) AS soSanPham
            FROM chuong_trinh_khuyen_mai km
            LEFT JOIN km_san_pham ksp ON ksp.ma_khuyen_mai = km.ma_khuyen_mai
            GROUP BY km.ma_khuyen_mai, km.ma_khuyen_mai_code, km.ten_khuyen_mai,
                     km.loai_giam, km.gia_tri_giam, km.don_toi_thieu,
                     km.bat_dau, km.ket_thuc, km.trang_thai
            ORDER BY km.bat_dau DESC LIMIT 300
            """);
    }

    public List<Map<String, Object>> getPurchaseRequests() {
        return jdbcTemplate.queryForList("""
            SELECT dn.so_de_nghi AS soDeNghi, ch.ten_cua_hang AS cuaHang,
                   k.ten_kho AS kho, dn.ngay_de_nghi AS ngayDeNghi,
                   COUNT(ct.ma_ct_de_nghi) AS soDongSanPham,
                   COALESCE(SUM(ct.so_luong_de_nghi), 0) AS tongSoLuong,
                   dn.trang_thai AS trangThai, dn.ly_do AS lyDo
            FROM de_nghi_nhap_hang dn
            JOIN kho k ON k.ma_kho = dn.ma_kho
            JOIN cua_hang ch ON ch.ma_cua_hang = k.ma_cua_hang
            LEFT JOIN ct_de_nghi_nhap ct ON ct.ma_de_nghi = dn.ma_de_nghi
            GROUP BY dn.ma_de_nghi, dn.so_de_nghi, ch.ten_cua_hang, k.ten_kho,
                     dn.ngay_de_nghi, dn.trang_thai, dn.ly_do
            ORDER BY dn.ngay_de_nghi DESC LIMIT 300
            """);
    }

    public List<Map<String, Object>> getOperations() {
        return jdbcTemplate.queryForList("""
            SELECT ch.ma_cua_hang_code AS maCuaHang, ch.ten_cua_hang AS cuaHang,
                   kv.ten_khu_vuc AS khuVuc, ch.trang_thai AS trangThaiCuaHang,
                   COUNT(DISTINCT CASE WHEN nv.trang_thai = 'DANG_LAM' THEN nv.ma_nhan_vien END) AS nhanVienDangLam,
                   COUNT(DISTINCT hh.ma_hang_hong) AS phieuHangHong,
                   COUNT(DISTINCT cp.ma_de_nghi_chi) AS deNghiChiPhi
            FROM cua_hang ch
            JOIN khu_vuc kv ON kv.ma_khu_vuc = ch.ma_khu_vuc
            LEFT JOIN nhan_vien nv ON nv.ma_cua_hang = ch.ma_cua_hang
            LEFT JOIN kho k ON k.ma_cua_hang = ch.ma_cua_hang
            LEFT JOIN phieu_hang_hong hh ON hh.ma_kho = k.ma_kho
            LEFT JOIN de_nghi_chi_phi cp ON cp.ma_cua_hang = ch.ma_cua_hang
            GROUP BY ch.ma_cua_hang, ch.ma_cua_hang_code, ch.ten_cua_hang,
                     kv.ten_khu_vuc, ch.trang_thai
            ORDER BY ch.ten_cua_hang
            """);
    }
}
