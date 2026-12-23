package com.nhom6conga.foodchain.modules.chain.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public class ChainManagementRepository {
    private final NamedParameterJdbcTemplate jdbc;

    public ChainManagementRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private MapSqlParameterSource scopeParams(boolean all, List<Long> areas) {
        return new MapSqlParameterSource()
                .addValue("xemToanChuoi", all)
                .addValue("maKhuVucList", areas == null || areas.isEmpty() ? List.of(-1L) : areas);
    }

    public List<Map<String, Object>> getInventory(boolean all, List<Long> areas, String keyword) {
        String sql = """
            SELECT
                kv.ten_khu_vuc AS tenKhuVuc,
                ch.ten_cua_hang AS tenCuaHang,
                k.ten_kho AS tenKho,
                sp.ma_san_pham_code AS maSanPham,
                sp.ten_san_pham AS tenSanPham,
                dv.ten_don_vi AS donVi,
                COALESCE(SUM(tk.so_luong), 0) AS soLuongTon,
                sp.muc_ton_toi_thieu AS mucTonToiThieu,
                DATE_FORMAT(MIN(CASE
                    WHEN tk.so_luong > 0 THEN lh.han_su_dung
                    ELSE NULL
                END), '%d/%m/%Y') AS hanSuDungGanNhat,
                CASE
                    WHEN MIN(CASE WHEN tk.so_luong > 0 THEN lh.han_su_dung END) < CURRENT_DATE
                        THEN 'HET_HAN'
                    WHEN MIN(CASE WHEN tk.so_luong > 0 THEN lh.han_su_dung END)
                         <= DATE_ADD(CURRENT_DATE, INTERVAL 30 DAY)
                        THEN 'SAP_HET_HAN'
                    WHEN COALESCE(SUM(tk.so_luong), 0) <= sp.muc_ton_toi_thieu
                        THEN 'TON_THAP'
                    ELSE 'BINH_THUONG'
                END AS tinhTrang
            FROM ton_kho tk
            JOIN kho k ON tk.ma_kho = k.ma_kho
            JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
            JOIN khu_vuc kv ON ch.ma_khu_vuc = kv.ma_khu_vuc
            JOIN san_pham sp ON tk.ma_san_pham = sp.ma_san_pham
            JOIN don_vi_tinh dv ON sp.ma_don_vi = dv.ma_don_vi
            LEFT JOIN lo_hang lh ON tk.ma_lo_hang = lh.ma_lo_hang
            WHERE (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList))
              AND (
                    :keyword = ''
                    OR sp.ma_san_pham_code LIKE CONCAT('%', :keyword, '%')
                    OR sp.ten_san_pham LIKE CONCAT('%', :keyword, '%')
                    OR ch.ten_cua_hang LIKE CONCAT('%', :keyword, '%')
                    OR k.ten_kho LIKE CONCAT('%', :keyword, '%')
                  )
            GROUP BY
                kv.ma_khu_vuc, kv.ten_khu_vuc,
                ch.ma_cua_hang, ch.ten_cua_hang,
                k.ma_kho, k.ten_kho,
                sp.ma_san_pham, sp.ma_san_pham_code,
                sp.ten_san_pham, dv.ten_don_vi, sp.muc_ton_toi_thieu
            ORDER BY kv.ten_khu_vuc, ch.ten_cua_hang, sp.ten_san_pham
            """;
        MapSqlParameterSource params = scopeParams(all, areas)
                .addValue("keyword", keyword == null ? "" : keyword.trim());
        return jdbc.queryForList(sql, params);
    }

    public List<Map<String, Object>> getPromotions(boolean all, List<Long> areas) {
        String sql = """
            SELECT km.ma_khuyen_mai_code AS maKhuyenMai, km.ten_khuyen_mai AS tenKhuyenMai,
                   km.loai_giam AS loaiGiam, km.gia_tri_giam AS giaTriGiam,
                   km.don_toi_thieu AS donToiThieu, km.ngan_sach AS nganSach,
                   DATE_FORMAT(km.bat_dau, '%d/%m/%Y %H:%i') AS batDau,
                   DATE_FORMAT(km.ket_thuc, '%d/%m/%Y %H:%i') AS ketThuc,
                   km.trang_thai AS trangThai, tk.ten_dang_nhap AS nguoiTao,
                   COALESCE(COUNT(DISTINCT ks.ma_san_pham),0) AS soSanPham
            FROM chuong_trinh_khuyen_mai km
            JOIN tai_khoan tk ON km.nguoi_tao=tk.ma_tai_khoan
            LEFT JOIN km_san_pham ks ON km.ma_khuyen_mai=ks.ma_khuyen_mai
            WHERE (:xemToanChuoi = TRUE OR EXISTS (
                SELECT 1 FROM km_san_pham ksp JOIN ton_kho t ON ksp.ma_san_pham=t.ma_san_pham
                JOIN kho k ON t.ma_kho=k.ma_kho JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang
                WHERE ksp.ma_khuyen_mai=km.ma_khuyen_mai AND ch.ma_khu_vuc IN (:maKhuVucList)))
            GROUP BY km.ma_khuyen_mai, km.ma_khuyen_mai_code, km.ten_khuyen_mai,
                     km.loai_giam, km.gia_tri_giam, km.don_toi_thieu, km.ngan_sach,
                     km.bat_dau, km.ket_thuc, km.trang_thai, tk.ten_dang_nhap
            ORDER BY km.bat_dau DESC
            """;
        return jdbc.queryForList(sql, scopeParams(all, areas));
    }

    public List<Map<String, Object>> getPurchaseRequests(boolean all, List<Long> areas) {
        String sql = """
            SELECT dn.so_de_nghi AS soDeNghi, DATE_FORMAT(dn.ngay_de_nghi, '%d/%m/%Y %H:%i') AS ngayDeNghi,
                   kv.ten_khu_vuc AS tenKhuVuc, ch.ten_cua_hang AS tenCuaHang,
                   k.ten_kho AS tenKho, tk.ten_dang_nhap AS nguoiDeNghi,
                   dn.trang_thai AS trangThai, dn.ly_do AS lyDo,
                   COUNT(ct.ma_ct_de_nghi) AS soDongHang,
                   COALESCE(SUM(ct.so_luong_de_nghi),0) AS tongSoLuong
            FROM de_nghi_nhap_hang dn
            JOIN kho k ON dn.ma_kho=k.ma_kho
            JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang
            JOIN khu_vuc kv ON ch.ma_khu_vuc=kv.ma_khu_vuc
            JOIN tai_khoan tk ON dn.ma_nguoi_de_nghi=tk.ma_tai_khoan
            LEFT JOIN ct_de_nghi_nhap ct ON dn.ma_de_nghi=ct.ma_de_nghi
            WHERE (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList))
            GROUP BY dn.ma_de_nghi, dn.so_de_nghi, dn.ngay_de_nghi, kv.ten_khu_vuc,
                     ch.ten_cua_hang, k.ten_kho, tk.ten_dang_nhap, dn.trang_thai, dn.ly_do
            ORDER BY dn.ngay_de_nghi DESC
            """;
        return jdbc.queryForList(sql, scopeParams(all, areas));
    }

    public List<Map<String, Object>> getOrders(boolean all, List<Long> areas) {
        String sql = """
            SELECT COUNT(DISTINCT hd.ma_hoa_don) AS soDonHang,
                   COUNT(DISTINCT CASE WHEN hd.trang_thai='CHO_THANH_TOAN' THEN hd.ma_hoa_don END) AS choThanhToan,
                   COUNT(DISTINCT CASE WHEN hd.trang_thai='DA_THANH_TOAN' THEN hd.ma_hoa_don END) AS daThanhToan,
                   COUNT(DISTINCT CASE WHEN hd.trang_thai='DA_HUY' THEN hd.ma_hoa_don END) AS daHuy
            FROM hoa_don hd
            JOIN cua_hang ch ON hd.ma_cua_hang=ch.ma_cua_hang
            WHERE (:xemToanChuoi = TRUE OR ch.ma_khu_vuc IN (:maKhuVucList))
            """;
        return jdbc.queryForList(sql, scopeParams(all, areas));
    }

    public List<Map<String, Object>> getTransfers(boolean all, List<Long> areas) {
        String sql = """
            SELECT COUNT(DISTINCT pd.ma_dieu_chuyen) AS soPhieu,
                   COUNT(DISTINCT CASE WHEN pd.trang_thai='CHO_DUYET' THEN pd.ma_dieu_chuyen END) AS choDuyet,
                   COUNT(DISTINCT CASE WHEN pd.trang_thai IN ('DA_DUYET','DANG_VAN_CHUYEN') THEN pd.ma_dieu_chuyen END) AS dangXuLy,
                   COUNT(DISTINCT CASE WHEN pd.trang_thai='CHO_XU_LY_CHENH_LECH' THEN pd.ma_dieu_chuyen END) AS canXuLy
            FROM phieu_dieu_chuyen pd
            JOIN kho k ON pd.ma_kho_xuat=k.ma_kho
            JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang
            JOIN kho kd ON pd.ma_kho_nhan=kd.ma_kho
            JOIN cua_hang chd ON kd.ma_cua_hang=chd.ma_cua_hang
            WHERE (:xemToanChuoi = TRUE OR ch.ma_khu_vuc IN (:maKhuVucList) OR chd.ma_khu_vuc IN (:maKhuVucList))
            """;
        return jdbc.queryForList(sql, scopeParams(all, areas));
    }

    public List<Map<String, Object>> getOperations(boolean all, List<Long> areas,
                                                    LocalDateTime from, LocalDateTime to) {
        String sql = """
            SELECT DATE_FORMAT(nk.tao_luc, '%d/%m/%Y %H:%i:%s') AS taoLuc, COALESCE(tk.ten_dang_nhap,'Hệ thống') AS taiKhoan,
                   nk.hanh_dong AS hanhDong, nk.doi_tuong AS doiTuong,
                   nk.ma_doi_tuong AS maDoiTuong, nk.dia_chi_ip AS diaChiIp,
                   ch.ten_cua_hang AS tenCuaHang, kv.ten_khu_vuc AS tenKhuVuc
            FROM nhat_ky_hoat_dong nk
            LEFT JOIN tai_khoan tk ON nk.ma_tai_khoan=tk.ma_tai_khoan
            LEFT JOIN nhan_vien nv ON tk.ma_nhan_vien=nv.ma_nhan_vien
            LEFT JOIN cua_hang ch ON nv.ma_cua_hang=ch.ma_cua_hang
            LEFT JOIN khu_vuc kv ON ch.ma_khu_vuc=kv.ma_khu_vuc
            WHERE nk.tao_luc >= :fromDate AND nk.tao_luc < :toDate
              AND (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList))
            ORDER BY nk.tao_luc DESC LIMIT 500
            """;
        MapSqlParameterSource params = scopeParams(all, areas)
                .addValue("fromDate", from).addValue("toDate", to);
        return jdbc.queryForList(sql, params);
    }


}
